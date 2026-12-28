import { TrPipe } from '../../../core/i18n/tr.pipe';
import { ChangeDetectionStrategy, Component, OnDestroy, OnInit, inject, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { RouterLink } from '@angular/router';
import { ProfilResponse } from '../../../core/models/modeles';
import { messageErreur } from '../../../core/outils';
import { EtablissementService } from '../../../core/services/etablissement.service';
import { ProfilService } from '../../../core/services/profil.service';
import { PhotoEtablissementComponent } from '../../../shared/components/photo-etablissement/photo-etablissement.component';

const LARGEUR_ENVOI = 1600;

/** Ce que les donneurs voient de l'établissement : la vraie photo de l'entrée, l'adresse, le repère et les horaires. */
@Component({
  selector: 'bz-etablissement-fiche',
  standalone: true,
  imports: [FormsModule, RouterLink, TrPipe, PhotoEtablissementComponent],
  changeDetection: ChangeDetectionStrategy.OnPush,
  template: `
    <div class="page">
      <div><h1>{{ 'Votre établissement' | tr }}</h1><p class="gris-texte">{{ 'Ce que les donneurs voient de vous sur les demandes et la page des hôpitaux.' | tr }}</p></div>
      @if (erreur()) { <p class="message message--erreur" role="alert">{{ erreur() | tr }}</p> }
      @if (succes()) { <p class="message message--ok" role="status">{{ succes() | tr }}</p> }
      @if (profil(); as p) {
        <div class="deux-colonnes">
          <section class="bloc">
            <div><h2>{{ 'Photo de votre établissement' | tr }}</h2><p class="gris-texte">{{ "Une vraie photo rassure les familles et aide les donneurs à trouver l'entrée." | tr }}</p></div>
            <div class="cadre-photo">
              <bz-photo-etablissement [local]="apercu()" [nom]="p.nomEtablissement ?? ''" ratio="4 / 3" />
              @if (p.photoEtablissementMiseAJour) {
                <span class="statut-photo" [class.ok]="p.photoEtablissementValidee">{{ p.photoEtablissementValidee ? ('Visible par les donneurs' | tr) : ('En attente du coordinateur' | tr) }}</span>
              }
            </div>
            <div class="actions">
              <label class="btn btn--marine">{{ (p.photoEtablissementMiseAJour ? 'Changer la photo' : 'Choisir une photo') | tr }}<input type="file" class="sr" accept="image/jpeg,image/png" (change)="choisir($event)" [disabled]="envoi()"></label>
              <label class="btn">{{ 'Prendre une photo' | tr }}<input type="file" class="sr" accept="image/*" capture="environment" (change)="choisir($event)" [disabled]="envoi()"></label>
              @if (p.photoEtablissementMiseAJour) { <button type="button" class="lien" (click)="supprimer()">{{ 'Retirer' | tr }}</button> }
            </div>
            <ul class="conseils">
              <li>{{ "La façade ou l'entrée de la banque de sang, en plein jour." | tr }}</li>
              <li>{{ 'Aucun patient ni membre du personnel reconnaissable.' | tr }}</li>
              <li>{{ 'Photo JPEG ou PNG, 5 Mo au maximum.' | tr }}</li>
            </ul>
            <p class="note">{{ "Un coordinateur vérifie chaque nouvelle photo avant qu'elle apparaisse." | tr }}</p>
          </section>

          <section class="bloc">
            <p class="surtitre-petit">{{ 'Aperçu pour les donneurs' | tr }}</p>
            <article class="apercu">
              <div class="haut"><bz-photo-etablissement [local]="apercu()" [nom]="p.nomEtablissement ?? ''" /><span class="groupe">O-</span></div>
              <div class="corps-apercu"><b>{{ p.nomEtablissement }}</b><span class="gris-texte">{{ p.ville }}</span><span class="rouge">{{ 'Il manque 2 donneurs' | tr }}</span></div>
            </article>

            <form class="formulaire" (ngSubmit)="enregistrer()">
              <h2>{{ 'Informations affichées' | tr }}</h2>
              <div class="champ"><label for="adr">{{ 'Quartier ou adresse' | tr }}</label><input id="adr" name="adresse" [(ngModel)]="adresse" maxlength="200"></div>
              <div class="champ"><label for="rep">{{ 'Point de repère' | tr }}</label><input id="rep" name="repere" [(ngModel)]="repere" maxlength="300" [placeholder]="'Face à la pharmacie du carrefour, portail bleu' | tr"></div>
              <div class="champ"><label for="hor">{{ "Horaires d'accueil des donneurs" | tr }}</label><input id="hor" name="horaires" [(ngModel)]="horaires" maxlength="300" [placeholder]="'Lundi au samedi, 7 h 30 – 15 h' | tr"></div>
              <button class="btn btn--agir" [disabled]="envoi()">{{ 'Enregistrer' | tr }}</button>
            </form>

            <a class="lien-dossier" routerLink="/etablissement/dossier">
              <svg width="18" height="18" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2.2" stroke-linecap="round" stroke-linejoin="round" aria-hidden="true"><path d="M12 3l7 3v6c0 4-3 7.5-7 9-4-1.5-7-5-7-9V6z"/><path d="M9 12l2 2 4-4"/></svg>
              {{ (p.autorisationVerifiee ? 'Autorisation du ministère vérifiée' : 'Autorisation du ministère : voir mon dossier') | tr }}
            </a>
          </section>
        </div>
      } @else if (!erreur()) { <p role="status">{{ 'Chargement…' | tr }}</p> }
    </div>
  `,
  styles: `
    .gris-texte { color: var(--gris); }
    .deux-colonnes { display: grid; grid-template-columns: minmax(0, 1.1fr) minmax(0, .9fr); gap: 20px; align-items: start; }
    @media (max-width: 900px) { .deux-colonnes { grid-template-columns: minmax(0, 1fr); } }
    .cadre-photo { position: relative; border-radius: 14px; overflow: hidden; }
    .statut-photo { position: absolute; left: 12px; top: 12px; padding: 5px 10px; border-radius: 999px; background: #FFF4D6; color: #7A5200; font-size: 12px; font-weight: 700; }
    .statut-photo.ok { background: var(--fond-bleu); color: #0F4F9C; }
    .actions label { cursor: pointer; }
    .conseils { list-style: disc; padding-left: 20px; display: flex; flex-direction: column; gap: 4px; font-size: 14px; }
    .note { padding: 10px 12px; border-radius: 10px; background: var(--fond); font-size: 13px; color: var(--gris); }
    .surtitre-petit { font-size: 12px; font-weight: 700; letter-spacing: .06em; text-transform: uppercase; color: var(--gris); }
    .apercu { border-radius: 18px; overflow: hidden; background: var(--blanc); box-shadow: 0 0 0 1px rgb(20 33 61 / .08), 0 10px 30px -20px rgb(20 33 61 / .4); }
    .haut { position: relative; }
    .groupe { position: absolute; left: 14px; bottom: -22px; display: grid; place-items: center; width: 48px; height: 48px; border-radius: 14px; background: var(--rouge); color: var(--blanc); font-weight: 800; box-shadow: 0 0 0 4px var(--blanc); }
    .corps-apercu { display: flex; flex-direction: column; gap: 2px; padding: 30px 18px 16px; font-size: 14px; }
    .corps-apercu b { font-size: 15px; }
    .formulaire { max-width: none; margin-top: 8px; }
    .lien-dossier { display: inline-flex; align-items: center; gap: 8px; font-weight: 600; font-size: 14px; color: #0F4F9C; }
  `
})
export class FicheComponent implements OnInit, OnDestroy {
  private service = inject(EtablissementService);
  private profils = inject(ProfilService);
  profil = signal<ProfilResponse | null>(null);
  apercu = signal<string | null>(null);
  envoi = signal(false);
  erreur = signal<string | null>(null);
  succes = signal<string | null>(null);
  adresse = '';
  repere = '';
  horaires = '';

  ngOnInit() {
    this.profils.consulter().subscribe({ next: (p) => this.recevoir(p), error: (e) => this.erreur.set(messageErreur(e)) });
  }

  ngOnDestroy() {
    this.remplacerApercu(null);
  }

  private recevoir(p: ProfilResponse) {
    this.profil.set(p);
    this.adresse = p.adresse ?? '';
    this.repere = p.repere ?? '';
    this.horaires = p.horaires ?? '';
    if (p.photoEtablissementMiseAJour) {
      this.service.photo().subscribe({ next: (b) => this.remplacerApercu(URL.createObjectURL(b)), error: () => undefined });
    } else {
      this.remplacerApercu(null);
    }
  }

  private remplacerApercu(url: string | null) {
    const ancienne = this.apercu();
    this.apercu.set(url);
    if (ancienne) URL.revokeObjectURL(ancienne);
  }

  async choisir(evenement: Event) {
    const champ = evenement.target as HTMLInputElement;
    const fichier = champ.files?.[0];
    champ.value = '';
    if (!fichier) return;
    this.erreur.set(null);
    this.succes.set(null);
    if (fichier.size > 5 * 1024 * 1024) return this.erreur.set('La photo ne doit pas dépasser 5 Mo');
    this.envoi.set(true);
    try {
      const image = await this.reduire(fichier);
      this.service.envoyerPhoto(image).subscribe({
        next: (p) => { this.envoi.set(false); this.recevoir(p); this.succes.set("Photo envoyée. Elle apparaîtra dès qu'un coordinateur l'aura vérifiée."); },
        error: (e) => { this.envoi.set(false); this.erreur.set(messageErreur(e)); }
      });
    } catch {
      this.envoi.set(false);
      this.erreur.set('Cette photo est illisible');
    }
  }

  supprimer() {
    this.service.supprimerPhoto().subscribe({ next: (p) => this.recevoir(p), error: (e) => this.erreur.set(messageErreur(e)) });
  }

  enregistrer() {
    this.envoi.set(true);
    this.erreur.set(null);
    this.succes.set(null);
    this.profils.mettreAJour({ adresse: this.adresse.trim(), repere: this.repere, horaires: this.horaires }).subscribe({
      next: (p) => { this.envoi.set(false); this.profil.set(p); this.succes.set('Informations enregistrées.'); },
      error: (e) => { this.envoi.set(false); this.erreur.set(messageErreur(e)); }
    });
  }

  /** Une photo de téléphone de plusieurs Mo est réduite avant l'envoi ; le serveur la redessine en 4:3. */
  private async reduire(fichier: File): Promise<Blob> {
    const image = await createImageBitmap(fichier, { imageOrientation: 'from-image' });
    const echelle = Math.min(1, LARGEUR_ENVOI / image.width);
    const toile = document.createElement('canvas');
    toile.width = Math.round(image.width * echelle);
    toile.height = Math.round(image.height * echelle);
    toile.getContext('2d')!.drawImage(image, 0, 0, toile.width, toile.height);
    image.close();
    return new Promise((ok, ko) => toile.toBlob((b) => (b ? ok(b) : ko(new Error('image'))), 'image/jpeg', 0.88));
  }
}
