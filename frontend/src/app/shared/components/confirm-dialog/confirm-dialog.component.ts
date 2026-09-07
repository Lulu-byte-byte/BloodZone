import { Component, EventEmitter, Input, Output } from '@angular/core';

@Component({
  selector: 'bz-confirm-dialog',
  standalone: true,
  templateUrl: './confirm-dialog.component.html',
  styleUrl: './confirm-dialog.component.scss'
})
export class ConfirmDialogComponent {
  @Input() titre = 'Confirmer l\'action';
  @Input() message = 'Êtes-vous sûr de vouloir continuer ?';
  @Input() texteConfirmer = 'Confirmer';
  @Input() texteAnnuler = 'Annuler';
  @Input() ouvert = false;

  @Output() confirmer = new EventEmitter<void>();
  @Output() annuler = new EventEmitter<void>();
}
