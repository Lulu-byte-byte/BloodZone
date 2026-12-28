import { TrPipe, DateLPipe } from '../../../core/i18n/tr.pipe';
import { ChangeDetectionStrategy, Component, OnInit, inject, signal } from '@angular/core';
import { RouterLink } from '@angular/router';
import { DossierAutorisation, DossierAutorisationRequest } from '../../../core/models/modeles';
import { messageErreur } from '../../../core/outils';
import { EtablissementService } from '../../../core/services/etablissement.service';
import { FormulaireAutorisationComponent } from '../../../shared/components/formulaire-autorisation/formulaire-autorisation.component';

/** Où en est la vérification de l'autorisation, et l'envoi d'une nouvelle pièce si le coordinateur la demande. */
@Component({
  selector: 'bz-etablissement-dossier',
  standalone: true,
  imports: [RouterLink, TrPipe, DateLPipe, FormulaireAutorisationComponent],
  changeDetection: ChangeDetectionStrategy.OnPush,
  template: `
    <div class="page dossier">
      @if (dossier(); as d) {
        @if (d.statutValidation === 'REJETE') {
          <h1>{{ "Votre établissement n'a pas été accepté" | tr }}</h1>
          @if (d.messageCoordinateur) { <p class="mot mot--rouge"><b>{{ 'Motif' | tr }}</b>{{ d.messageCoordinateur }}</p> }
          <p>{{ 'Pour toute question, écrivez-nous depuis la' | tr }} <a routerLink="/contact">{{ 'page Contact' | tr }}</a>.</p>
        } @else if (formulaire() || !d.pieceDeposee || d.pieceDemandee) {
          <h1>{{ d.pieceDemandee ? ("Le coordinateur a besoin d'une autre pièce" | tr) : ("Envoyez l'acte qui autorise votre établissement" | tr) }}</h1>
          @if (d.pieceDemandee && d.messageCoordinateur) { <p class="mot mot--rouge"><b>{{ 'Message du coordinateur' | tr }}</b>{{ d.messageCoordinateur }}</p> }
          @if (!d.pieceDeposee && d.dateLimite) {
            <p class="mot">{{ 'Pour rassurer les familles, chaque établissement doit maintenant envoyer cet acte. Faites-le avant le {date} pour continuer à publier des demandes.' | tr: { date: (d.dateLimite | dateL: 'd MMMM y') } }}</p>
          } @else if (!d.pieceDemandee) {
            <p class="gris-texte">{{ "Les familles font confiance à chaque demande publiée ici. Pour cela, aucun compte n'est ouvert sans l'acte officiel qui autorise votre établissement à exercer." | tr }}</p>
          }
          @if (succes()) { <p class="message message--ok" role="status">{{ succes() | tr }}</p> }
          <div class="carte-form"><bz-formulaire-autorisation libelle="Envoyer le document" [envoi]="envoi()" [erreur]="erreur()" (valide)="envoyer($event)" /></div>
          @if (formulaire()) { <button type="button" class="lien" (click)="formulaire.set(false)">{{ 'Annuler' | tr }}</button> }
        } @else {
          @if (succes()) { <p class="message message--ok" role="status">{{ succes() | tr }}</p> }
          <h1>{{ d.autorisationVerifiee ? ('Votre autorisation est vérifiée' | tr) : ('Merci, votre dossier est entre de bonnes mains.' | tr) }}</h1>
          @if (!d.autorisationVerifiee) {
            <p class="gris-texte">{{ d.statutValidation === 'VALIDE'
              ? ('Un coordinateur vérifie votre autorisation. Vous continuez à publier vos demandes pendant ce temps.' | tr)
              : ('Un coordinateur vérifie votre autorisation. Vous pourrez publier des demandes dès que votre établissement sera validé.' | tr) }}</p>
          }
          <ol class="suivi-etapes">
            <li class="faite"><span class="puce"><svg width="14" height="14" viewBox="0 0 24 24" fill="none" stroke="#fff" stroke-width="3" stroke-linecap="round" stroke-linejoin="round" aria-hidden="true"><path d="M5 12l5 5 9-10"/></svg></span>
              <div><b>{{ 'Dossier reçu' | tr }}</b><span>{{ d.dateDepot | dateL: 'd MMMM' }} · {{ (d.statutJuridique === 'PUBLIC' ? 'acte de création' : "arrêté d'autorisation") | tr }}{{ d.numeroAutorisation ? ' n° ' + d.numeroAutorisation : '' }}</span></div></li>
            <li [class.faite]="d.autorisationVerifiee" [class.en-cours]="!d.autorisationVerifiee"><span class="puce">@if (d.autorisationVerifiee) { <svg width="14" height="14" viewBox="0 0 24 24" fill="none" stroke="#fff" stroke-width="3" stroke-linecap="round" stroke-linejoin="round" aria-hidden="true"><path d="M5 12l5 5 9-10"/></svg> }</span>
              <div><b>{{ 'Vérification' | tr }}</b><span>{{ d.autorisationVerifiee ? ('Vérifiée le {date}' | tr: { date: (d.dateVerification | dateL: 'd MMMM y') }) : ("Le coordinateur compare l'acte à vos informations et appelle votre établissement. Comptez en général deux jours ouvrés." | tr) }}</span></div></li>
            <li [class.faite]="d.autorisationVerifiee"><span class="puce">@if (d.autorisationVerifiee) { <svg width="14" height="14" viewBox="0 0 24 24" fill="none" stroke="#fff" stroke-width="3" stroke-linecap="round" stroke-linejoin="round" aria-hidden="true"><path d="M5 12l5 5 9-10"/></svg> }</span>
              <div><b>{{ 'Badge « Autorisation vérifiée »' | tr }}</b><span>{{ 'Il apparaît sur vos demandes et sur la page des hôpitaux.' | tr }}</span></div></li>
          </ol>
          <p class="surtitre-petit">{{ 'Ce que voient les familles' | tr }}</p>
          <div class="apercu">
            <span class="initiales">{{ initiales(d.nomEtablissement) }}</span>
            <div><b>{{ d.nomEtablissement }}{{ d.ville ? ' · ' + d.ville : '' }}</b>
              @if (d.autorisationVerifiee) { <span class="verifie"><svg width="15" height="15" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2.4" stroke-linecap="round" stroke-linejoin="round" aria-hidden="true"><path d="M12 3l7 3v6c0 4-3 7.5-7 9-4-1.5-7-5-7-9V6z"/><path d="M9 12l2 2 4-4"/></svg>{{ 'Autorisation du ministère vérifiée par BloodZone' | tr }}</span> }
              @else { <span class="petit gris-texte">{{ 'Le badge apparaîtra ici une fois la vérification faite.' | tr }}</span> }
            </div>
          </div>
          <p class="petit gris-texte">{{ "Le coordinateur peut vous demander une autre pièce : vous recevrez un email et pourrez l'envoyer d'ici." | tr }}
            <button type="button" class="lien" (click)="formulaire.set(true)">{{ 'Envoyer un nouvel acte' | tr }}</button></p>
          @if (d.statutValidation === 'VALIDE') { <a class="btn" routerLink="/etablissement/tableau-de-bord">{{ 'Aller à mon tableau de bord' | tr }}</a> }
        }
      } @else if (erreur()) {
        <p class="message message--erreur" role="alert">{{ erreur() | tr }}</p>
      } @else {
        <p role="status">{{ 'Chargement…' | tr }}</p>
      }
    </div>
  `,
  styles: `
    .dossier { max-width: 640px; }
    h1 { font-size: clamp(24px, 3vw, 30px); letter-spacing: -.03em; font-weight: 800; }
    .gris-texte { color: var(--gris); }
    .mot { display: flex; flex-direction: column; gap: 4px; padding: 14px 16px; border-radius: 12px; background: var(--fond-bleu); }
    .mot--rouge { background: var(--fond-rouge); }
    .mot b { font-size: 13px; }
    .carte-form { padding: 20px; border-radius: 16px; background: var(--blanc); box-shadow: var(--ombre); }
    .suivi-etapes { display: flex; flex-direction: column; gap: 16px; padding: 20px; border-radius: 16px; background: var(--blanc); box-shadow: var(--ombre); }
    .suivi-etapes li { display: flex; gap: 12px; }
    .suivi-etapes li div { display: flex; flex-direction: column; font-size: 14px; }
    .suivi-etapes li span:not(.puce) { color: var(--gris); font-size: 13px; }
    .puce { flex: none; display: grid; place-items: center; width: 24px; height: 24px; border-radius: 50%; box-shadow: inset 0 0 0 2px #C9D0DC; }
    .faite .puce { background: var(--rouge); box-shadow: none; }
    .en-cours .puce { background: var(--bleu); box-shadow: 0 0 0 4px var(--fond-bleu); }
    .surtitre-petit { font-size: 12px; font-weight: 700; letter-spacing: .06em; text-transform: uppercase; color: var(--gris); }
    .apercu { display: flex; align-items: center; gap: 12px; padding: 14px; border-radius: 14px; background: var(--blanc); box-shadow: var(--ombre); }
    .apercu > div { display: flex; flex-direction: column; gap: 2px; }
    .initiales { flex: none; display: grid; place-items: center; width: 40px; height: 40px; border-radius: 10px; background: var(--rouge); color: var(--blanc); font-weight: 800; font-size: 14px; }
  `
})
export class DossierComponent implements OnInit {
  private service = inject(EtablissementService);
  dossier = signal<DossierAutorisation | null>(null);
  formulaire = signal(false);
  envoi = signal(false);
  erreur = signal<string | null>(null);
  succes = signal<string | null>(null);

  ngOnInit() {
    this.service.dossier().subscribe({ next: (d) => this.dossier.set(d), error: (e) => this.erreur.set(messageErreur(e)) });
  }

  initiales(nom: string) {
    return nom.split(/\s+/).filter((m) => m.length > 2).slice(0, 2).map((m) => m[0].toUpperCase()).join('') || nom.slice(0, 2).toUpperCase();
  }

  envoyer(dossier: { donnees: DossierAutorisationRequest; piece: File }) {
    this.envoi.set(true);
    this.erreur.set(null);
    this.service.deposerDossier(dossier.donnees, dossier.piece).subscribe({
      next: (d) => { this.envoi.set(false); this.formulaire.set(false); this.dossier.set(d); this.succes.set('Document envoyé. Un coordinateur va le vérifier.'); },
      error: (e) => { this.envoi.set(false); this.erreur.set(messageErreur(e)); }
    });
  }
}
