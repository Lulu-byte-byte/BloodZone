import { DatePipe } from '@angular/common';
import { Component, OnInit, inject, signal, ChangeDetectionStrategy } from '@angular/core';
import { StockSang } from '../../../core/models/modeles';
import { messageErreur } from '../../../core/outils';
import { EtablissementService } from '../../../core/services/etablissement.service';

@Component({
  selector: 'bz-etablissement-stock',
  standalone: true,
  imports: [DatePipe],
  templateUrl: './stock.component.html',
  changeDetection: ChangeDetectionStrategy.Eager,
  styleUrl: './stock.component.scss'
})
export class StockComponent implements OnInit {
  private service = inject(EtablissementService);
  stocks = signal<StockSang[] | null>(null);
  erreur = signal<string | null>(null);

  ngOnInit() {
    this.service.stock().subscribe({ next: (l) => this.stocks.set(l), error: (e) => this.erreur.set(messageErreur(e)) });
  }

  saisir(stock: StockSang, champ: HTMLInputElement) {
    const valeur = champ.valueAsNumber;
    if (Number.isInteger(valeur) && valeur >= 0) this.changer(stock, valeur);
    else champ.value = String(stock.quantitePoches);
  }

  changer(stock: StockSang, quantite: number) {
    const remplacer = (nouveau: StockSang) =>
      this.stocks.update((l) => l!.map((s) => (s.groupeSanguin === stock.groupeSanguin ? nouveau : s)));
    // Affiché tout de suite, rétabli si le serveur refuse
    remplacer({ ...stock, quantitePoches: quantite });
    this.erreur.set(null);
    this.service.mettreAJourStock(stock.groupeSanguin, quantite).subscribe({
      next: (s) => { if (this.actuel(stock)?.quantitePoches === quantite) remplacer(s); },
      error: (e) => { remplacer(stock); this.erreur.set(messageErreur(e)); }
    });
  }

  private actuel(stock: StockSang) {
    return this.stocks()?.find((s) => s.groupeSanguin === stock.groupeSanguin);
  }
}
