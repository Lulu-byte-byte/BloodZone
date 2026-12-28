import { TrPipe } from '../../core/i18n/tr.pipe';
import { ChangeDetectionStrategy, Component, computed, inject } from '@angular/core';
import { toSignal } from '@angular/core/rxjs-interop';
import { ActivatedRoute, RouterLink } from '@angular/router';
import { map } from 'rxjs';
import { ARTICLES } from './articles';
import { IllustrationComponent } from '../../shared/components/illustration/illustration.component';

@Component({
  selector: 'bz-article',
  standalone: true,
  imports: [RouterLink, TrPipe, IllustrationComponent],
  changeDetection: ChangeDetectionStrategy.OnPush,
  template: `
    <div class="large">
      @if (article(); as a) {
        <article class="avec-cote">
          <div class="texte-long">
            <header class="entete-page" style="padding-left: 0">
              <p class="categorie">{{ a.categorie | tr }}</p>
              <h1>{{ a.titre | tr }}</h1>
              <p>{{ a.resume | tr }}</p>
            </header>
            <bz-illustration class="dessin" [nom]="a.illustration" />
            @for (s of a.sections; track s.titre) {
              <h2>{{ s.titre | tr }}</h2>
              @for (p of s.paragraphes; track $index) { <p>{{ p | tr }}</p> }
            }
          </div>
          <aside class="cote section">
            <div class="encart">
              <h2>{{ 'À lire aussi' | tr }}</h2>
              <ul>
                @for (autre of autres(); track autre.slug) { <li><a [routerLink]="['/conseils', autre.slug]">{{ autre.titre | tr }}</a></li> }
              </ul>
            </div>
            <div class="encart encart--marine">
              <h2>{{ 'Donner près de chez vous' | tr }}</h2>
              <p>{{ 'Voyez les demandes ouvertes par les hôpitaux du réseau.' | tr }}</p>
              <a class="btn btn--agir" routerLink="/demandes" style="margin-top: 16px">{{ 'Demandes urgentes' | tr }}</a>
            </div>
          </aside>
        </article>
      } @else {
        <header class="entete-page"><h1>{{ 'Article introuvable' | tr }}</h1><p><a routerLink="/conseils">{{ 'Voir tous les conseils' | tr }}</a></p></header>
      }
    </div>
  `
})
export class ArticleComponent {
  private slug = toSignal(inject(ActivatedRoute).paramMap.pipe(map((p) => p.get('slug'))));
  article = computed(() => ARTICLES.find((a) => a.slug === this.slug()));
  autres = computed(() => ARTICLES.filter((a) => a.slug !== this.slug()));
}
