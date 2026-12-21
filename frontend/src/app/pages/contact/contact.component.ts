import { TrPipe } from '../../core/i18n/tr.pipe';
import { ChangeDetectionStrategy, Component, inject, signal } from '@angular/core';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { ChampValideDirective } from '../../shared/directives/champ-valide.directive';
import { messageErreur } from '../../core/outils';
import { PublicService } from '../../core/services/public.service';

@Component({
  selector: 'bz-contact',
  standalone: true,
  imports: [ReactiveFormsModule, ChampValideDirective, TrPipe],
  changeDetection: ChangeDetectionStrategy.OnPush,
  template: `
    <div class="large">
      <header class="entete-page">
        <h1>{{ 'Contact' | tr }}</h1>
        <p>{{ 'Une question sur le site, un partenariat avec votre hôpital ou un problème avec votre compte : écrivez-nous, un coordinateur vous répond par email.' | tr }}</p>
      </header>
      <div class="avec-cote section">
        <div>
          @if (envoye()) {
            <p class="message message--ok" role="status">{{ envoye() | tr }}</p>
          } @else {
            <form class="formulaire" [formGroup]="formulaire" (ngSubmit)="envoyer()" novalidate>
              @if (erreur()) { <p class="message message--erreur" role="alert">{{ erreur() | tr }}</p> }
              <div class="deux">
                <div class="champ"><label for="nom">{{ 'Nom' | tr }}</label><input id="nom" formControlName="nom" autocomplete="name" maxlength="100" bzChamp>@if (aRevoir('nom')) { <span class="erreur-champ">{{ 'Indiquez votre nom.' | tr }}</span> }</div>
                <div class="champ"><label for="email">{{ 'Email' | tr }}</label><input id="email" type="email" formControlName="email" autocomplete="email" maxlength="150" bzChamp>@if (aRevoir('email')) { <span class="erreur-champ">{{ 'Vérifiez cette adresse email.' | tr }}</span> }</div>
              </div>
              <div class="champ">
                <label for="sujet">{{ 'Sujet' | tr }}</label>
                <select id="sujet" formControlName="sujet" bzChamp>
                  <option value="">{{ 'Choisissez' | tr }}</option>
                  @for (s of sujets; track s) { <option [value]="s">{{ s | tr }}</option> }
                </select>
              </div>
              <div class="champ"><label for="message">{{ 'Message' | tr }}</label><textarea id="message" rows="7" formControlName="message" maxlength="3000" bzChamp></textarea>@if (aRevoir('message')) { <span class="erreur-champ">{{ 'Au moins 10 caractères.' | tr }}</span> }</div>
              <div class="piege" aria-hidden="true"><label for="site">{{ 'Site web' | tr }}</label><input id="site" formControlName="site" tabindex="-1" autocomplete="off"></div>
              <p class="petit">{{ "Ne mettez pas d'information médicale dans ce message. Pour une urgence, adressez-vous directement à l'hôpital." | tr }}</p>
              <button class="btn btn--agir" [disabled]="envoi()">{{ envoi() ? ('Envoi…' | tr) : ('Envoyer' | tr) }}</button>
            </form>
          }
        </div>
        <aside class="cote">
          <div class="encart">
            <h2>{{ 'Vous êtes un hôpital ?' | tr }}</h2>
            <p>{{ "Vous pouvez aussi inscrire directement votre établissement : un coordinateur vérifie la demande avant d'ouvrir le compte." | tr }}</p>
          </div>
        </aside>
      </div>
    </div>
  `,
  styles: `.formulaire { max-width: 640px; } textarea { resize: vertical; } .piege { position: absolute; left: -9999px; }`
})
export class ContactComponent {
  private publicService = inject(PublicService);
  sujets = ['Question sur le site', 'Partenariat avec un hôpital', 'Problème avec mon compte', 'Autre'];
  envoi = signal(false);
  envoye = signal<string | null>(null);
  erreur = signal<string | null>(null);
  formulaire = inject(FormBuilder).nonNullable.group({
    nom: ['', [Validators.required, Validators.maxLength(100)]],
    email: ['', [Validators.required, Validators.email]],
    sujet: ['', Validators.required],
    message: ['', [Validators.required, Validators.minLength(10), Validators.maxLength(3000)]],
    site: ['']
  });

  aRevoir(nom: 'nom' | 'email' | 'sujet' | 'message'): boolean {
    const c = this.formulaire.controls[nom];
    return c.touched && c.invalid;
  }

  envoyer() {
    this.formulaire.markAllAsTouched();
    if (this.formulaire.invalid) {
      const c = this.formulaire.controls;
      this.erreur.set(c.nom.invalid ? 'Indiquez votre nom.' : c.email.invalid ? 'Indiquez un email valide.'
        : c.sujet.invalid ? 'Choisissez un sujet.' : 'Votre message doit faire au moins 10 caractères.');
      return;
    }
    this.envoi.set(true);
    this.erreur.set(null);
    this.publicService.contact(this.formulaire.getRawValue()).subscribe({
      next: (r) => { this.envoye.set(r.message); this.envoi.set(false); },
      error: (e) => { this.erreur.set(messageErreur(e)); this.envoi.set(false); }
    });
  }
}
