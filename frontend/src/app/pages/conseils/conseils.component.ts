import { ChangeDetectionStrategy, Component, computed, signal } from '@angular/core';
import { RouterLink } from '@angular/router';
import { ARTICLES } from './articles';

@Component({
  selector: 'bz-conseils',
  standalone: true,
  imports: [RouterLink],
  changeDetection: ChangeDetectionStrategy.OnPush,
  template: `
    <div class="large">
      <header class="entete-page">
        <h1>Conseils</h1>
        <p>Pour préparer votre don, comprendre ce que devient votre poche et répondre aux questions de vos proches.</p>
      </header>
      <div class="avec-cote section">
        <div>
          @if (liste().length) {
            <div class="cartes">
              @for (a of liste(); track a.slug) {
                <article class="carte-article">
                  <img [src]="a.photo" [alt]="a.legende" width="900" height="600" loading="lazy">
                  <div>
                    <p class="categorie">{{ a.categorie }}</p>
                    <h2 ><a [routerLink]="['/conseils', a.slug]">{{ a.titre }}</a></h2>
                    <p>{{ a.resume }}</p>
                  </div>
                </article>
              }
            </div>
          } @else {
            <p>Aucun article ne correspond à votre recherche.</p>
          }
        </div>
        <aside class="cote">
          <div class="encart">
            <label for="recherche"><b>Rechercher</b></label>
            <input id="recherche" type="search" class="recherche" placeholder="Un mot, une question…" (input)="mot.set(champ.value)" #champ>
          </div>
          <div class="encart">
            <h2>Catégories</h2>
            <ul>
              <li><button type="button" class="lien" [attr.aria-pressed]="!categorie()" (click)="categorie.set(null)">Toutes</button></li>
              @for (c of categories; track c) {
                <li><button type="button" class="lien" [attr.aria-pressed]="categorie() === c" (click)="categorie.set(c)">{{ c }}</button></li>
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
