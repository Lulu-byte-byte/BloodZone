import { TrPipe, DateLPipe } from '../../../core/i18n/tr.pipe';
import { ChangeDetectionStrategy, Component, OnDestroy, OnInit, inject, signal } from '@angular/core';
import { RouterLink } from '@angular/router';
import { DossierAutorisation, PhotoAVerifier } from '../../../core/models/modeles';
import { messageErreur } from '../../../core/outils';
import { CoordinateurService } from '../../../core/services/coordinateur.service';

/** Ce qui attend un coordinateur : les actes d'autorisation et les nouvelles photos d'établissement. */
@Component({
  selector: 'bz-coordinateur-verifications',
  standalone: true,
  imports: [RouterLink, TrPipe, DateLPipe],
  changeDetection: ChangeDetectionStrategy.OnPush,
  template: `
    <div class="page">
      <div><h1>{{ 'À vérifier' | tr }}</h1><p class="gris-texte">{{ "Aucun établissement ne publie de demande sans l'acte qui l'autorise à exercer. Vous êtes la dernière vérification avant les familles." | tr }}</p></div>
      @if (erreur()) { <p class="message message--erreur" role="alert">{{ erreur() | tr }}</p> }

      <section class="bloc">
        <h2>{{ "Actes d'autorisation" | tr }}</h2>
        @if (dossiers(); as liste) {
          <ul class="liste">
            @for (d of liste; track d.utilisateurId) {
              <li>
                <div>
                  <h3>{{ d.nomEtablissement }}</h3>
                  <p class="gris-texte">{{ d.ville }} · {{ (d.statutJuridique === 'PUBLIC' ? 'Public' : 'Privé') | tr }} · {{ 'reçu le {date}' | tr: { date: (d.dateDepot | dateL: 'd MMMM') } }}
                    @if (d.statutValidation === 'VALIDE') { · <span class="bleu">{{ 'déjà actif, à régulariser' | tr }}</span> }</p>
                </div>
                <a class="btn btn--mini btn--marine" [routerLink]="['/coordinateur/verifications', d.utilisateurId]">{{ 'Vérifier' | tr }}</a>
              </li>
            } @empty { <li class="vide">{{ 'Aucun dossier en attente.' | tr }}</li> }
          </ul>
        } @else { <p role="status">{{ 'Chargement…' | tr }}</p> }
      </section>

      <section class="bloc">
        <h2>{{ 'Photos des établissements' | tr }}</h2>
        <p class="petit gris-texte">{{ "Acceptez une façade ou une entrée, en plein jour. Refusez une photo où un patient ou un soignant est reconnaissable, ou qui ne montre pas l'établissement." | tr }}</p>
        @if (photos(); as liste) {
          <ul class="photos">
            @for (p of liste; track p.utilisateurId) {
              <li>
                @if (images()[p.utilisateurId]; as src) { <img [src]="src" [alt]="('Photo envoyée par' | tr) + ' ' + p.nomEtablissement" width="1280" height="960"> }
                @else { <span class="squelette" style="aspect-ratio: 4 / 3"></span> }
                <div class="legende"><b>{{ p.nomEtablissement }}</b><span class="petit gris-texte">{{ p.ville }} · {{ p.dateEnvoi | dateL: "d MMM 'à' H'h'mm" }}</span></div>
                <div class="actions">
                  <button type="button" class="btn btn--ok btn--mini" (click)="approuver(p)">{{ 'Accepter' | tr }}</button>
                  <button type="button" class="lien" (click)="refuser(p)">{{ 'Refuser' | tr }}</button>
                </div>
              </li>
            } @empty { <li class="vide">{{ 'Aucune photo en attente.' | tr }}</li> }
          </ul>
        }
      </section>
    </div>
  `,
  styles: `
    .gris-texte { color: var(--gris); }
    .liste li { display: flex; align-items: center; justify-content: space-between; gap: 12px; padding: 12px 0; }
    .liste li + li { box-shadow: inset 0 1px 0 var(--bord); }
    .photos { display: grid; grid-template-columns: repeat(auto-fill, minmax(220px, 1fr)); gap: 14px; }
    .photos li:not(.vide) { display: flex; flex-direction: column; gap: 8px; padding: 10px; border-radius: 14px; box-shadow: var(--ombre); }
    .photos img, .photos .squelette { width: 100%; aspect-ratio: 4 / 3; object-fit: cover; border-radius: 10px; }
    .legende { display: flex; flex-direction: column; }
  `
})
export class VerificationsComponent implements OnInit, OnDestroy {
  private service = inject(CoordinateurService);
  dossiers = signal<DossierAutorisation[] | null>(null);
  photos = signal<PhotoAVerifier[] | null>(null);
  images = signal<Record<number, string>>({});
  erreur = signal<string | null>(null);

  ngOnInit() {
    this.charger();
  }

  ngOnDestroy() {
    Object.values(this.images()).forEach((u) => URL.revokeObjectURL(u));
  }

  private charger() {
    this.service.verifications().subscribe({ next: (l) => this.dossiers.set(l), error: (e) => this.erreur.set(messageErreur(e)) });
    this.service.photos().subscribe({
      next: (l) => {
        this.photos.set(l);
        l.filter((p) => !this.images()[p.utilisateurId]).forEach((p) => this.service.photo(p.utilisateurId).subscribe({
          next: (b) => this.images.update((m) => ({ ...m, [p.utilisateurId]: URL.createObjectURL(b) })),
          error: () => undefined
        }));
      },
      error: (e) => this.erreur.set(messageErreur(e))
    });
  }

  approuver(p: PhotoAVerifier) {
    this.service.approuverPhoto(p.utilisateurId).subscribe({ next: () => this.charger(), error: (e) => this.erreur.set(messageErreur(e)) });
  }

  refuser(p: PhotoAVerifier) {
    this.service.refuserPhoto(p.utilisateurId).subscribe({ next: () => this.charger(), error: (e) => this.erreur.set(messageErreur(e)) });
  }
}
