import { TrPipe } from '../../core/i18n/tr.pipe';
import { ChangeDetectionStrategy, Component, computed, signal } from '@angular/core';
import { IllustrationComponent } from '../../shared/components/illustration/illustration.component';
import { RouterLink } from '@angular/router';
import { ARTICLES } from './articles';

@Component({
  selector: 'bz-conseils',
  standalone: true,
  imports: [RouterLink, TrPipe, IllustrationComponent],
  changeDetection: ChangeDetectionStrategy.OnPush,
  template: `
    <div class="large">
      <header class="entete-page">
        <h1>{{ 'Conseils' | tr }}</h1>
        <p>{{ 'Pour préparer votre don, comprendre ce que devient votre poche et répondre aux questions de vos proches.' | tr }}</p>
      </header>
      <div class="avec-cote section">
        <div>
          @if (liste().length) {
            <div class="cartes">
              @for (a of liste(); track a.slug) {
                <article class="carte-article">
                  <bz-illustration class="dessin" [nom]="a.illustration" />
                  <div>
                    <p class="categorie">{{ a.categorie | tr }}</p>
                    <h2 ><a [routerLink]="['/conseils', a.slug]">{{ a.titre | tr }}</a></h2>
                    <p>{{ a.resume | tr }}</p>
                  </div>
                </article>
              }
            </div>
          } @else {
            <p>{{ 'Aucun article ne correspond à votre recherche.' | tr }}</p>
          }
        </div>
        <aside class="cote">
          <div class="encart">
            <label for="recherche"><b>{{ 'Rechercher' | tr }}</b></label>
            <input id="recherche" type="search" class="recherche" [placeholder]="'Un mot, une question…' | tr" (input)="mot.set(champ.value)" #champ>
          </div>
          <div class="encart">
            <h2>{{ 'Catégories' | tr }}</h2>
            <ul>
              <li><button type="button" class="lien" [attr.aria-pressed]="!categorie()" (click)="categorie.set(null)">{{ 'Toutes' | tr }}</button></li>
              @for (c of categories; track c) {
                <li><button type="button" class="lien" [attr.aria-pressed]="categorie() === c" (click)="categorie.set(c)">{{ c | tr }}</button></li>
              }
            </ul>
          </div>
        </aside>
      </div>
    </div>
  `,
  styles: `
    .recherche { width: 100%; min-height: 40px; margin-top: 10px; padding: 8px 12px; border: 0; box-shadow: inset 0 0 0 1px rgb(20 33 61 / .2); border-radius: 8px; }
    .lien { min-height: 36px; padding: 4px 0; } .lien[aria-pressed=true] { color: var(--rouge); }
  `
})
export class ConseilsComponent {
  categories = [...new Set(ARTICLES.map((a) => a.categorie))];
  mot = signal('');
  categorie = signal<string | null>(null);
  liste = computed(() => {
    const mot = this.mot().trim().toLowerCase();
    return ARTICLES.filter((a) => !this.categorie() || a.categorie === this.categorie())
      .filter((a) => !mot || [a.titre, a.resume, ...a.sections.flatMap((s) => [s.titre, ...s.paragraphes])].join(' ').toLowerCase().includes(mot));
  });
}
