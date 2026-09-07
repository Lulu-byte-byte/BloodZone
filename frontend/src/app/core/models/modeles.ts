export type Role = 'DONNEUR' | 'ETABLISSEMENT' | 'COORDINATEUR';

export interface Utilisateur {
  nom: string;
  email: string;
  role: Role;
  token: string;
}

export interface InscriptionRequest {
  nom: string;
  email: string;
  motDePasse: string;
  role: Role;
  nomEtablissement?: string;
  typeEtablissement?: string;
  ville?: string;
  adresse?: string;
  telephone?: string;
}

export interface ConnexionRequest {
  email: string;
  motDePasse: string;
}

export interface ProfilResponse {
  id: number;
  nom: string;
  email: string;
  role: Role;
  methodeConnexion: string;
  dateCreation: string;
  derniereConnexion: string | null;
  groupeSanguin?: string;
  dateNaissance?: string;
  ville?: string;
  telephone?: string;
  dateDernierDon?: string;
  nomEtablissement?: string;
  typeEtablissement?: string;
  adresse?: string;
  statutValidation?: string;
}

export interface TableauDeBordDonneur {
  totalDons: number;
  eligibleMaintenant: boolean;
  prochaineDateEligibilite: string | null;
  viesSauvees: number;
  demandesUrgentesActives: number;
  groupeSanguin: string | null;
}

export interface DemandeUrgente {
  id: number;
  groupeSanguinRecherche: string;
  quantiteNecessaire: number;
  niveauUrgence: 'ELEVEE' | 'MOYENNE' | 'FAIBLE';
  description: string;
  dateCreation: string;
  dateLimite: string;
  statut: 'OUVERTE' | 'CLOTUREE';
  nomEtablissement: string;
  villeEtablissement: string;
  profilEtablissementId: number;
}

export interface RendezVous {
  id: number;
  nomDonneur: string;
  nomEtablissement: string;
  dateRendezVous: string;
  creneauHoraire: string;
  statut: 'PLANIFIE' | 'CONFIRME' | 'EFFECTUE' | 'ANNULE';
}

export interface Don {
  id: number;
  dateDon: string;
  quantiteMl: number;
  groupeSanguin: string;
  statutValidation: string;
  nomEtablissement: string;
}

export interface TableauDeBordEtablissement {
  stocks: StockSang[];
  demandesUrgentesActives: number;
  rendezVousSemaine: number;
  donsCollectesMois: number;
}

export interface StockSang {
  id: number;
  groupeSanguin: string;
  quantitePoches: number;
  dateMiseAJour: string;
}

export interface TableauDeBordCoordinateur {
  totalDonneurs: number;
  totalEtablissementsActifs: number;
  totalDonsReseau: number;
  demandesUrgentesOuvertes: number;
  repartitionParGroupeSanguin: Record<string, number>;
}

export interface UtilisateurAdmin {
  id: number;
  nom: string;
  email: string;
  role: Role;
  compteActif: boolean;
  methodeConnexion: string;
  dateCreation: string;
  statutValidationEtablissement: string | null;
}

export const GROUPES_SANGUINS = ['A+', 'A-', 'B+', 'B-', 'AB+', 'AB-', 'O+', 'O-'];
