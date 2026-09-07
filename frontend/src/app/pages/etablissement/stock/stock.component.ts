import { Component, OnInit, inject, signal } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { EtablissementService } from '../../../core/services/etablissement.service';
import { StockSang } from '../../../core/models/modeles';

@Component({
  selector: 'bz-etablissement-stock',
  standalone: true,
  imports: [CommonModule, FormsModule],
  templateUrl: './stock.component.html',
  styleUrl: './stock.component.scss'
})
export class StockComponent implements OnInit {
  private etablissementService = inject(EtablissementService);

  stocks = signal<StockSang[]>([]);
  chargement = signal(true);
  enregistrementId = signal<number | null>(null);
  valeursSaisies: Record<string, number> = {};

  ngOnInit() {
    this.charger();
  }

  charger() {
    this.chargement.set(true);
    this.etablissementService.stock().subscribe((liste) => {
      this.stocks.set(liste);
      liste.forEach((s) => (this.valeursSaisies[s.groupeSanguin] = s.quantitePoches));
      this.chargement.set(false);
    });
  }

  enregistrer(stock: StockSang) {
    this.enregistrementId.set(stock.id);
    const nouvelleValeur = this.valeursSaisies[stock.groupeSanguin];
    this.etablissementService.mettreAJourStock(stock.groupeSanguin, nouvelleValeur).subscribe({
      next: (mis) => {
        this.stocks.update((liste) => liste.map((s) => (s.id === mis.id ? mis : s)));
        this.enregistrementId.set(null);
      },
      error: () => this.enregistrementId.set(null)
    });
  }
}