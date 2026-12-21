import { DatePipe } from '@angular/common';
import { Component, OnInit, computed, inject, signal, ChangeDetectionStrategy } from '@angular/core';
import { Don } from '../../../core/models/modeles';
import { messageErreur } from '../../../core/outils';
import { EtablissementService } from '../../../core/services/etablissement.service';
import { ConfirmDialogComponent } from '../../../shared/components/confirm-dialog/confirm-dialog.component';

@Component({
  selector: 'bz-etablissement-dons',
  standalone: true,
  imports: [DatePipe, ConfirmDialogComponent],
  templateUrl: './dons.component.html',
  changeDetection: ChangeDetectionStrategy.Eager,
  styleUrl: './dons.component.scss'
})
export class DonsComponent implements OnInit {
  private service = inject(EtablissementService);
  dons = signal<Don[] | null>(null);
  choix = signal<{ don: Don; conforme: boolean } | null>(null);
  erreur = signal<string | null>(null);
  attente = computed(() => (this.dons() ?? []).filter((d) => d.statutValidation === 'EN_ANALYSE'));
  traites = computed(() => (this.dons() ?? []).filter((d) => d.statutValidation !== 'EN_ANALYSE'));

  ngOnInit() {
    this.service.dons().subscribe({ next: (l) => this.dons.set(l), error: (e) => this.erreur.set(messageErreur(e)) });
  }

  enregistrer() {
    const c = this.choix();
    this.choix.set(null);
    if (!c) return;
    this.service.enregistrerAnalyse(c.don.id, c.conforme).subscribe({
      next: (d) => this.dons.update((l) => l!.map((x) => (x.id === d.id ? d : x))),
      error: (e) => this.erreur.set(messageErreur(e))
    });
  }
}
