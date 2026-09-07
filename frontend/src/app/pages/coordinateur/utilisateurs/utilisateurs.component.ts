import { Component, OnInit, signal } from '@angular/core';
import { CommonModule } from '@angular/common';
import { CoordinateurService } from '../../../core/services/coordinateur.service';
import { UtilisateurAdmin } from '../../../core/models/modeles';
import { ConfirmDialogComponent } from '../../../shared/components/confirm-dialog/confirm-dialog.component';

@Component({
  selector: 'bz-coordinateur-utilisateurs',
  standalone: true,
  imports: [CommonModule, ConfirmDialogComponent],
  templateUrl: './utilisateurs.component.html',
  styleUrl: './utilisateurs.component.scss'
})
export class UtilisateursComponent implements OnInit {
  utilisateurs = signal<UtilisateurAdmin[]>([]);
  chargement = signal(true);
  filtreRole = signal<string>('TOUS');
  idADesactiver = signal<number | null>(null);

  constructor(private coordinateurService: CoordinateurService) {}

  ngOnInit() {
    this.charger();
  }

  charger() {
    this.chargement.set(true);
    this.coordinateurService.utilisateurs().subscribe((liste) => {
      this.utilisateurs.set(liste);
      this.chargement.set(false);
    });
  }

  get utilisateursFiltres(): UtilisateurAdmin[] {
    const filtre = this.filtreRole();
    return filtre === 'TOUS' ? this.utilisateurs() : this.utilisateurs().filter((u) => u.role === filtre);
  }

  valider(id: number) {
    this.coordinateurService.validerEtablissement(id).subscribe(() => this.charger());
  }

  rejeter(id: number) {
    this.coordinateurService.rejeterEtablissement(id).subscribe(() => this.charger());
  }

  demanderDesactivation(id: number) {
    this.idADesactiver.set(id);
  }

  confirmerDesactivation() {
    const id = this.idADesactiver();
    if (!id) return;
    this.coordinateurService.desactiverUtilisateur(id).subscribe(() => {
      this.idADesactiver.set(null);
      this.charger();
    });
  }
}
