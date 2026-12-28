import { TrPipe, DateLPipe } from '../../../core/i18n/tr.pipe';
import { ChangeDetectionStrategy, Component, OnDestroy, OnInit, computed, inject, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { DomSanitizer, SafeResourceUrl } from '@angular/platform-browser';
import { ActivatedRoute, Router, RouterLink } from '@angular/router';
import { DossierAutorisation, VerificationAutorisation } from '../../../core/models/modeles';
import { messageErreur } from '../../../core/outils';
import { CoordinateurService } from '../../../core/services/coordinateur.service';

type Controle = keyof VerificationAutorisation;

/** Le coordinateur compare l'acte aux informations déclarées, point par point, avant d'ouvrir le compte. */
@Component({
  selector: 'bz-coordinateur-verifier-dossier',
  standalone: true,
  imports: [FormsModule, RouterLink, TrPipe, DateLPipe],
  changeDetection: ChangeDetectionStrategy.OnPush,
  template: `
    <div class="page">
      <a class="retour" routerLink="/coordinateur/verifications">← {{ 'Tous les dossiers' | tr }}</a>
      @if (erreur()) { <p class="message message--erreur" role="alert">{{ erreur() | tr }}</p> }
      @if (dossier(); as d) {
        <div class="tete">
          <div><p class="petit gris-texte">{{ 'Dossier reçu le {date}' | tr: { date: (d.dateDepot | dateL: 'd MMMM') } }}</p><h1>{{ d.nomEtablissement }}</h1></div>
          <span class="statut" [class.ok]="d.autorisationVerifiee">{{ d.autorisationVerifiee ? ('Vérifié' | tr) : d.pieceDemandee ? ('Autre pièce demandée' | tr) : ('En attente de vérification' | tr) }}</span>
        </div>
        <div class="deux-colonnes">
          <section class="bloc document">
            <div class="tete-bloc"><h2>{{ (d.statutJuridique === 'PUBLIC' ? 'Acte de création' : "Arrêté d'autorisation") | tr }}</h2><span class="petit gris-texte">{{ type(d.typePiece) }} · {{ taille(d.taillePiece) }}</span></div>
            @if (apercu(); as a) {
              @if (d.typePiece === 'application/pdf') { <iframe [src]="a" [title]="'Aperçu du document' | tr"></iframe> }
              @else { <img [src]="a" [alt]="'Aperçu du document' | tr"> }
            } @else if (d.pieceDeposee) {
              <button type="button" class="ouvrir" (click)="charger()">{{ 'Afficher le document' | tr }}</button>
            } @else { <p class="vide">{{ "Aucun document n'a été envoyé." | tr }}</p> }
            <div class="actions">
              @if (url()) { <a class="btn" [href]="url()" target="_blank" rel="noopener">{{ 'Ouvrir en grand' | tr }}</a> }
            </div>
            <p class="petit gris-texte">{{ 'Votre consultation est enregistrée dans le journal de sécurité.' | tr }}</p>
          </section>

          <div class="colonne">
            <section class="bloc">
              <h2>{{ "Déclaré par l'établissement" | tr }}</h2>
              <dl class="declare">
                <div><dt>{{ 'Statut' | tr }}</dt><dd>{{ (d.statutJuridique === 'PUBLIC' ? 'Public' : 'Privé, laïc ou confessionnel') | tr }}</dd></div>
                <div><dt>{{ "N° de l'acte" | tr }}</dt><dd>{{ d.numeroAutorisation }}</dd></div>
                <div><dt>{{ 'Date' | tr }}</dt><dd>{{ d.dateAutorisation | dateL: 'd MMMM y' }}</dd></div>
                @if (d.categorieAutorisation) { <div><dt>{{ 'Catégorie' | tr }}</dt><dd>{{ d.categorieAutorisation }}</dd></div> }
                <div><dt>{{ 'Ville' | tr }}</dt><dd>{{ d.adresse ? d.adresse + ', ' : '' }}{{ d.ville }}</dd></div>
                <div><dt>{{ 'Responsable' | tr }}</dt><dd>{{ d.responsable }} · {{ d.email }}</dd></div>
                <div><dt>{{ 'Téléphone' | tr }}</dt><dd>{{ d.telephone }}</dd></div>
              </dl>
            </section>

            @if (!d.autorisationVerifiee && d.statutValidation !== 'REJETE') {
              <section class="bloc">
                <h2>{{ 'Avant de valider, vérifiez' | tr }}</h2>
                <p class="petit gris-texte">{{ 'Les cinq points sont obligatoires.' | tr }}</p>
                <div class="controles">
                  @for (c of controles; track c.cle) {
                    <label><input type="checkbox" [checked]="coches()[c.cle]" (change)="cocher(c.cle, $any($event.target).checked)"><span>{{ c.libelle | tr }}</span></label>
                  }
                </div>
              </section>

              <section class="bloc">
                <h2>{{ "Message à l'établissement" | tr }}</h2>
                <div class="champ"><label for="msg" class="sr">{{ 'Message' | tr }}</label>
                  <textarea id="msg" rows="3" [(ngModel)]="message" [placeholder]="'Obligatoire si vous demandez une autre pièce ou refusez' | tr"></textarea></div>
                <div class="actions">
                  <button type="button" class="btn btn--agir" [disabled]="!tousCoches() || envoi()" (click)="valider()">{{ 'Valider' | tr }}</button>
                  <button type="button" class="btn" [disabled]="envoi()" (click)="autrePiece()">{{ 'Demander une autre pièce' | tr }}</button>
                  @if (d.statutValidation !== 'VALIDE') { <button type="button" class="btn" [disabled]="envoi()" (click)="refuser()">{{ 'Refuser' | tr }}</button> }
                </div>
                <p class="petit gris-texte">{{ '« Valider » reste grisé tant que les cinq points ne sont pas cochés.' | tr }}</p>
              </section>
            }
          </div>
        </div>
      } @else if (!erreur()) { <p role="status">{{ 'Chargement…' | tr }}</p> }
    </div>
  `,
  styles: `
    .gris-texte { color: var(--gris); }
    .retour { font-size: 14px; font-weight: 600; text-decoration: none; color: var(--gris); }
    .tete { display: flex; flex-wrap: wrap; align-items: flex-end; justify-content: space-between; gap: 10px; }
    .statut { padding: 6px 12px; border-radius: 999px; background: #FFF4D6; color: #7A5200; font-size: 13px; font-weight: 700; }
    .statut.ok { background: var(--fond-bleu); color: #0F4F9C; }
    .deux-colonnes { display: grid; grid-template-columns: minmax(0, 1.1fr) minmax(0, 1fr); gap: 20px; align-items: start; }
    @media (max-width: 900px) { .deux-colonnes { grid-template-columns: minmax(0, 1fr); } }
    .colonne { display: flex; flex-direction: column; gap: 20px; }
    .document iframe, .document img, .ouvrir { width: 100%; min-height: 520px; border: 0; border-radius: 10px; background: var(--fond-2); object-fit: contain; }
    .ouvrir { display: grid; place-items: center; font-weight: 600; cursor: pointer; }
    .declare { display: grid; grid-template-columns: auto 1fr; gap: 8px 16px; font-size: 14px; }
    .declare > div { display: contents; }
    .declare dt { color: var(--gris); }
    .controles { display: flex; flex-direction: column; gap: 10px; }
    .controles label { display: flex; gap: 10px; font-size: 14px; line-height: 1.45; cursor: pointer; }
    .controles input { flex: none; margin-top: 3px; width: 16px; height: 16px; accent-color: var(--rouge); }
  `
})
export class VerifierDossierComponent implements OnInit, OnDestroy {
  private service = inject(CoordinateurService);
  private router = inject(Router);
  private nettoyeur = inject(DomSanitizer);
  private id = Number(inject(ActivatedRoute).snapshot.paramMap.get('id'));

  readonly controles: { cle: Controle; libelle: string }[] = [
    { cle: 'nomEtVilleConformes', libelle: "Le nom et la ville sur l'acte sont ceux du compte" },
    { cle: 'numeroEtDateConformes', libelle: 'Le numéro et la date correspondent à ce qui est déclaré' },
    { cle: 'cachetEtSignatureLisibles', libelle: "Le cachet et la signature de l'autorité sont présents et lisibles" },
    { cle: 'appelEtablissementFait', libelle: "Appel au numéro de l'établissement trouvé par vous-même, pas à celui du formulaire" },
    { cle: 'delegationConsulteeOuSansDoute', libelle: 'En cas de doute, confirmation auprès de la délégation régionale de la santé' }
  ];

  dossier = signal<DossierAutorisation | null>(null);
  url = signal<string | null>(null);
  apercu = signal<SafeResourceUrl | null>(null);
  coches = signal<VerificationAutorisation>({ nomEtVilleConformes: false, numeroEtDateConformes: false, cachetEtSignatureLisibles: false,
    appelEtablissementFait: false, delegationConsulteeOuSansDoute: false });
  tousCoches = computed(() => Object.values(this.coches()).every(Boolean));
  message = '';
  envoi = signal(false);
  erreur = signal<string | null>(null);

  ngOnInit() {
    this.service.dossier(this.id).subscribe({
      next: (d) => { this.dossier.set(d); if (d.pieceDeposee) this.charger(); },
      error: (e) => this.erreur.set(messageErreur(e))
    });
  }

  ngOnDestroy() {
    const u = this.url();
    if (u) URL.revokeObjectURL(u);
  }

  /** Le document est lu avec la session du coordinateur ; il ne passe jamais par une adresse publique. */
  charger() {
    this.service.piece(this.id).subscribe({
      next: (b) => {
        const u = URL.createObjectURL(b);
        this.url.set(u);
        this.apercu.set(this.nettoyeur.bypassSecurityTrustResourceUrl(u));
      },
      error: (e) => this.erreur.set(messageErreur(e))
    });
  }

  cocher(cle: Controle, valeur: boolean) {
    this.coches.update((c) => ({ ...c, [cle]: valeur }));
  }

  type(t: string | null) {
    return t === 'application/pdf' ? 'PDF' : t === 'image/png' ? 'PNG' : t ? 'JPEG' : '';
  }

  taille(o: number | null) {
    if (!o) return '';
    return o > 1024 * 1024 ? `${(o / 1024 / 1024).toFixed(1).replace('.', ',')} Mo` : `${Math.max(1, Math.round(o / 1024))} Ko`;
  }

  valider() {
    this.decider(this.service.validerEtablissement(this.id, this.coches()));
  }

  autrePiece() {
    if (this.message.trim().length < 10) return this.erreur.set("Expliquez à l'établissement ce qui ne va pas");
    this.decider(this.service.demanderAutrePiece(this.id, this.message.trim()));
  }

  refuser() {
    if (this.message.trim().length < 10) return this.erreur.set("Expliquez à l'établissement ce qui ne va pas");
    this.decider(this.service.refuserEtablissement(this.id, this.message.trim()));
  }

  private decider(appel: ReturnType<CoordinateurService['validerEtablissement']>) {
    this.envoi.set(true);
    this.erreur.set(null);
    appel.subscribe({
      next: () => this.router.navigate(['/coordinateur/verifications']),
      error: (e) => { this.envoi.set(false); this.erreur.set(messageErreur(e)); }
    });
  }
}
