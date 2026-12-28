import { TrPipe } from '../../../core/i18n/tr.pipe';
import { ChangeDetectionStrategy, Component, input, output, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { DossierAutorisationRequest } from '../../../core/models/modeles';
import { dateIso } from '../../../core/outils';

const OCTETS_MAX = 10 * 1024 * 1024;
const TYPES = ['application/pdf', 'image/jpeg', 'image/png'];

/**
 * L'acte qui autorise l'établissement à exercer : arrêté du ministère de la Santé publique (privé)
 * ou acte de création (public). Utilisé à l'inscription et pour envoyer une nouvelle pièce.
 */
@Component({
  selector: 'bz-formulaire-autorisation',
  standalone: true,
  imports: [FormsModule, TrPipe],
  changeDetection: ChangeDetectionStrategy.OnPush,
  template: `
    <form class="formulaire-acte" (ngSubmit)="envoyer()">
      <fieldset class="statut">
        <legend>{{ 'Votre établissement est' | tr }}</legend>
        <label class="option" [class.choisie]="statut() === 'PRIVE'">
          <input type="radio" name="statut" value="PRIVE" [checked]="statut() === 'PRIVE'" (change)="statut.set('PRIVE')">
          <span><b>{{ 'Privé, laïc ou confessionnel' | tr }}</b><span>{{ "Arrêté d'autorisation de création et d'ouverture délivré par le ministère de la Santé publique" | tr }}</span></span>
        </label>
        <label class="option" [class.choisie]="statut() === 'PUBLIC'">
          <input type="radio" name="statut" value="PUBLIC" [checked]="statut() === 'PUBLIC'" (change)="statut.set('PUBLIC')">
          <span><b>{{ 'Public' | tr }}</b><span>{{ 'Acte de création de la formation sanitaire publique (décret ou arrêté)' | tr }}</span></span>
        </label>
      </fieldset>

      <div class="champ">
        <span class="etiquette-champ">{{ (statut() === 'PUBLIC' ? "Copie de l'acte de création" : "Copie de l'arrêté") | tr }} <span class="rouge">*</span></span>
        <div class="depot" [class.rempli]="fichier()" (dragover)="$event.preventDefault()" (drop)="deposer($event)">
          @if (fichier(); as f) {
            <p class="nom-fichier"><b>{{ f.name }}</b> · {{ taille(f.size) }}</p>
            <button type="button" class="lien" (click)="fichier.set(null)">{{ 'Choisir un autre document' | tr }}</button>
          } @else {
            <svg width="28" height="28" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round" aria-hidden="true"><path d="M14 3H7a2 2 0 0 0-2 2v14a2 2 0 0 0 2 2h10a2 2 0 0 0 2-2V8z"/><path d="M14 3v5h5"/><path d="M12 17v-6"/><path d="M9.5 13.5 12 11l2.5 2.5"/></svg>
            <p><b>{{ 'Glissez le document ici' | tr }}</b></p>
            <p class="petit">{{ 'PDF, JPEG ou PNG, 10 Mo au maximum. Toutes les pages, lisibles, avec le cachet et la signature.' | tr }}</p>
            <div class="boutons-depot">
              <label class="btn btn--marine">{{ 'Choisir un fichier' | tr }}<input type="file" class="sr" accept="application/pdf,image/jpeg,image/png" (change)="choisir($event)"></label>
              <label class="btn">{{ 'Photographier le document' | tr }}<input type="file" class="sr" accept="image/*" capture="environment" (change)="choisir($event)"></label>
            </div>
          }
        </div>
      </div>

      <div class="trois-champs">
        <div class="champ"><label for="numero">{{ (statut() === 'PUBLIC' ? "Numéro de l'acte" : "Numéro de l'arrêté") | tr }} <span class="rouge">*</span></label>
          <input id="numero" name="numero" [(ngModel)]="numero" [placeholder]="aideNumero | tr" maxlength="120"></div>
        <div class="champ"><label for="date">{{ 'Date de signature' | tr }} <span class="rouge">*</span></label>
          <input id="date" name="date" type="date" [(ngModel)]="date" [max]="aujourdhui"></div>
        <div class="champ"><label for="categorie">{{ "Catégorie inscrite sur l'acte" | tr }}</label>
          <input id="categorie" name="categorie" [(ngModel)]="categorie" [placeholder]="'Hôpital, clinique, centre de santé…' | tr" maxlength="120"></div>
      </div>

      <label class="declaration">
        <input type="checkbox" name="declaration" [(ngModel)]="declaration">
        <span>{{ 'Je certifie que ce document est authentique et en vigueur, et que je suis habilité à inscrire cet établissement. Une fausse déclaration entraîne la fermeture du compte et peut être signalée aux autorités.' | tr }}</span>
      </label>

      <p class="prive"><svg width="18" height="18" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round" aria-hidden="true"><rect x="4" y="11" width="16" height="10" rx="2"/><path d="M8 11V7a4 4 0 0 1 8 0v4"/></svg>
        {{ "Ce document n'est jamais publié. Seuls les coordinateurs BloodZone peuvent l'ouvrir, et chaque ouverture est enregistrée dans le journal de sécurité." | tr }}</p>

      @if (probleme() || erreur()) { <p class="message message--erreur" role="alert">{{ (probleme() ?? erreur()) | tr }}</p> }
      <div class="pied">
        @if (retour()) { <button type="button" class="btn" (click)="precedent.emit()">{{ 'Retour' | tr }}</button> }
        <button class="btn btn--agir" [disabled]="envoi()">{{ envoi() ? ('Envoi…' | tr) : (libelle() | tr) }}</button>
      </div>
    </form>
  `,
  styles: `
    .formulaire-acte { display: flex; flex-direction: column; gap: 18px; }
    .statut { display: flex; flex-direction: column; gap: 10px; border: 0; margin: 0; padding: 0; }
    legend, .etiquette-champ { margin-bottom: 4px; font-weight: 600; font-size: 14px; }
    .option { display: flex; gap: 12px; padding: 12px 14px; border-radius: 10px; box-shadow: inset 0 0 0 1px rgb(20 33 61 / .15); cursor: pointer; }
    .option.choisie { background: var(--fond-rouge); box-shadow: inset 0 0 0 1.5px var(--rouge); }
    .option input { margin-top: 3px; accent-color: var(--rouge); }
    .option > span { display: flex; flex-direction: column; font-size: 13px; color: var(--gris); }
    .option b { font-size: 14px; color: var(--marine); }
    .depot { display: flex; flex-direction: column; align-items: center; gap: 6px; padding: 22px 16px; border-radius: 12px; border: 1.5px dashed rgb(20 33 61 / .25); background: var(--fond); text-align: center; color: var(--gris); }
    .depot b { color: var(--marine); }
    .depot.rempli { border-style: solid; border-color: var(--bleu); background: var(--fond-bleu); }
    .boutons-depot { display: flex; flex-wrap: wrap; justify-content: center; gap: 8px; margin-top: 8px; }
    .boutons-depot .btn { position: relative; cursor: pointer; }
    .nom-fichier { color: var(--marine); word-break: break-all; }
    .trois-champs { display: grid; grid-template-columns: repeat(auto-fit, minmax(150px, 1fr)); gap: 12px; }
    .declaration { display: flex; gap: 10px; font-size: 13px; line-height: 1.5; cursor: pointer; }
    .declaration input { flex: none; margin-top: 3px; accent-color: var(--rouge); }
    .prive { display: flex; gap: 10px; padding: 12px 14px; border-radius: 10px; background: var(--fond-bleu); font-size: 13px; line-height: 1.5; color: var(--marine); }
    .prive svg { flex: none; color: var(--bleu); }
    .pied { display: flex; justify-content: space-between; gap: 10px; }
    .pied .btn--agir { margin-left: auto; }
  `
})
export class FormulaireAutorisationComponent {
  libelle = input('Continuer');
  envoi = input(false);
  erreur = input<string | null>(null);
  retour = input(false);
  valide = output<{ donnees: DossierAutorisationRequest; piece: File }>();
  precedent = output<void>();

  aujourdhui = dateIso(new Date());
  aideNumero = "Tel qu'il figure sur l'acte";
  statut = signal<'PRIVE' | 'PUBLIC'>('PRIVE');
  fichier = signal<File | null>(null);
  probleme = signal<string | null>(null);
  numero = '';
  date = '';
  categorie = '';
  declaration = false;

  taille = (octets: number) => (octets > 1024 * 1024 ? `${(octets / 1024 / 1024).toFixed(1).replace('.', ',')} Mo` : `${Math.max(1, Math.round(octets / 1024))} Ko`);

  choisir(evenement: Event) {
    const champ = evenement.target as HTMLInputElement;
    this.prendre(champ.files?.[0] ?? null);
    champ.value = '';
  }

  deposer(evenement: DragEvent) {
    evenement.preventDefault();
    this.prendre(evenement.dataTransfer?.files?.[0] ?? null);
  }

  private prendre(f: File | null) {
    if (!f) return;
    if (!TYPES.includes(f.type)) return this.probleme.set('Format non reconnu : envoyez un PDF, une photo JPEG ou PNG');
    if (f.size > OCTETS_MAX) return this.probleme.set('Le document ne doit pas dépasser 10 Mo');
    this.probleme.set(null);
    this.fichier.set(f);
  }

  envoyer() {
    const f = this.fichier();
    if (!f) return this.probleme.set("Joignez la copie de l'acte qui autorise votre établissement à exercer");
    if (!this.numero.trim()) return this.probleme.set("Le numéro de l'acte est obligatoire");
    if (!this.date) return this.probleme.set("La date de signature de l'acte est obligatoire");
    if (!this.declaration) return this.probleme.set('Certifiez que le document est authentique et en vigueur');
    this.probleme.set(null);
    this.valide.emit({
      donnees: { statutJuridique: this.statut(), numeroAutorisation: this.numero.trim(), dateAutorisation: this.date,
        categorieAutorisation: this.categorie.trim() || undefined, declarationSurHonneur: true },
      piece: f
    });
  }
}
