import { ChangeDetectionStrategy, Component, computed, inject } from '@angular/core';
import { toSignal } from '@angular/core/rxjs-interop';
import { ActivatedRoute, RouterLink } from '@angular/router';
import { map } from 'rxjs';
import { ARTICLES } from './articles';

@Component({
  selector: 'bz-article',
  standalone: true,
  imports: [RouterLink],
  changeDetection: ChangeDetectionStrategy.OnPush,
  template: `
    <div class="large">
      @if (article(); as a) {
        <article class="avec-cote">
          <div class="texte-long">
            <header class="entete-page" style="padding-left: 0">
              <p class="categorie">{{ a.categorie }}</p>
              <h1>{{ a.titre }}</h1>
              <p>{{ a.resume }}</p>
            </header>
            <img class="photo-large" [src]="a.photo" width="900" height="600" [alt]="a.legende">
            @for (s of a.sections; track s.titre) {
              <h2>{{ s.titre }}</h2>
              @for (p of s.paragraphes; track $index) { <p>{{ p }}</p> }
            }
          </div>
          <aside class="cote section">
            <div class="encart">
              <h2>À lire aussi</h2>
              <ul>
                @for (autre of autres(); track autre.slug) { <li><a [routerLink]="['/conseils', autre.slug]">{{ autre.titre }}</a></li> }
              </ul>
            </div>
            <div class="encart encart--marine">
              <h2>Donner près de chez vous</h2>
              <p>Voyez les demandes ouvertes par les hôpitaux du réseau.</p>
              <a class="btn btn--agir" routerLink="/demandes" style="margin-top: 16px">Demandes urgentes</a>
            </div>
          </aside>
        </article>
      } @else {
        <header class="entete-page"><h1>Article introuvable</h1><p><a routerLink="/conseils">Voir tous les conseils</a></p></header>
      }
    </div>
  `
})
export class ArticleComponent {
  private slug = toSignal(inject(ActivatedRoute).paramMap.pipe(map((p) => p.get('slug'))));
  article = computed(() => ARTICLES.find((a) => a.slug === this.slug()));
  autres = computed(() => ARTICLES.filter((a) => a.slug !== this.slug()));
}
