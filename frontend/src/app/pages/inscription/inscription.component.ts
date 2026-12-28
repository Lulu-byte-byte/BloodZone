import { BoutonGoogleComponent } from '../../shared/components/bouton-google/bouton-google.component';
import { TrPipe } from '../../core/i18n/tr.pipe';
import { Component, inject, signal } from '@angular/core';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { ActivatedRoute, Router, RouterLink } from '@angular/router';
import { VILLES } from '../../core/models/modeles';
import { messageErreur, normaliserTelephone, telephoneCamerounais } from '../../core/outils';
import { ChampValideDirective } from '../../shared/directives/champ-valide.directive';
import { AuthService } from '../../core/services/auth.service';
import { DossierAutorisationRequest } from '../../core/models/modeles';
import { FormulaireAutorisationComponent } from '../../shared/components/formulaire-autorisation/formulaire-autorisation.component';

@Component({
  selector: 'bz-inscription',
  standalone: true,
  imports: [ReactiveFormsModule, RouterLink, ChampValideDirective, TrPipe, BoutonGoogleComponent, FormulaireAutorisationComponent],
  templateUrl: './inscription.component.html'
})
export class InscriptionComponent {
  auth = inject(AuthService);
  private router = inject(Router);
  villes = VILLES;
  etablissement = signal(inject(ActivatedRoute).snapshot.queryParamMap.get('type') === 'etablissement');
  envoi = signal(false);
  /** Établissement : 1 = établissement et responsable, 2 = acte d'autorisation. */
  etape = signal<1 | 2>(1);
  erreur = signal<string | null>(null);

  formulaire = inject(FormBuilder).nonNullable.group({
    nom: ['', Validators.required],
    email: ['', [Validators.required, Validators.email]],
    motDePasse: ['', [Validators.required, Validators.minLength(8)]],
    ville: ['', Validators.required],
    nomEtablissement: [''],
    typeEtablissement: ['HOPITAL'],
    adresse: [''],
    telephone: ['', telephoneCamerounais]
  });

  choisir(etablissement: boolean) {
    this.etablissement.set(etablissement);
    this.etape.set(1);
    this.erreur.set(null);
  }

  private premierProbleme(): string | null {
    const { nom, ville, email, motDePasse } = this.formulaire.controls;
    const v = this.formulaire.getRawValue();
    if (nom.invalid) return 'Indiquez votre nom.';
    if (this.etablissement() && !v.nomEtablissement.trim()) return "Indiquez le nom de l'établissement.";
    if (this.etablissement() && !v.telephone.trim()) return 'Indiquez le téléphone de la banque de sang.';
    if (this.etablissement() && this.formulaire.controls.telephone.invalid) return 'Ce numéro de téléphone ne semble pas camerounais (9 chiffres, commençant par 6 ou 2).';
    if (ville.invalid) return 'Indiquez votre ville.';
    if (email.invalid) return 'Vérifiez votre adresse email.';
    if (motDePasse.invalid) return 'Le mot de passe doit contenir au moins 8 caractères.';
    return null;
  }

  /** Vrai quand le champ a été quitté et qu'il n'est pas bon : l'erreur s'affiche sous le champ. */
  aRevoir(nom: keyof typeof this.formulaire.controls): boolean {
    const c = this.formulaire.controls[nom];
    return c.touched && c.invalid;
  }

  soumettre() {
    this.formulaire.markAllAsTouched();
    this.erreur.set(this.premierProbleme());
    if (this.erreur()) return;
    // Un établissement passe d'abord par l'acte d'autorisation
    if (this.etablissement()) {
      this.etape.set(2);
      window.scrollTo({ top: 0 });
      return;
    }
    this.envoyer();
  }

  envoyerEtablissement(dossier: { donnees: DossierAutorisationRequest; piece: File }) {
    this.envoyer(dossier);
  }

  private envoyer(dossier?: { donnees: DossierAutorisationRequest; piece: File }) {
    this.erreur.set(null);
    this.envoi.set(true);
    const v = this.formulaire.getRawValue();
    this.auth.inscrire({ ...v, telephone: normaliserTelephone(v.telephone) ?? v.telephone, role: this.etablissement() ? 'ETABLISSEMENT' : 'DONNEUR',
      ...(dossier ? { autorisation: dossier.donnees } : {}) }, dossier?.piece).subscribe({
      next: () => this.router.navigate(['/verification-code'], { queryParams: { email: v.email.trim(), ...(dossier ? { dossier: 1 } : {}) } }),
      error: (e) => {
        this.envoi.set(false);
        this.erreur.set(messageErreur(e));
      }
    });
  }
}
