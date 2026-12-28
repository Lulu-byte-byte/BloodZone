export type Role = 'DONNEUR' | 'ETABLISSEMENT' | 'COORDINATEUR';

export interface Utilisateur {
  nom: string;
  email: string;
  role: Role;
  token: string;
  codeRequis?: boolean;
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
  autorisation?: DossierAutorisationRequest;
}

/** Ce qui accompagne la copie de l'acte d'autorisation du ministère. */
export interface DossierAutorisationRequest {
  statutJuridique: 'PRIVE' | 'PUBLIC';
  numeroAutorisation: string;
  dateAutorisation: string;
  categorieAutorisation?: string;
  declarationSurHonneur: boolean;
}

export interface DossierAutorisation {
  utilisateurId: number;
  nomEtablissement: string;
  typeEtablissement: string;
  ville: string | null;
  adresse: string | null;
  telephone: string | null;
  responsable: string;
  email: string;
  dateInscription: string;
  statutValidation: 'EN_ATTENTE' | 'VALIDE' | 'REJETE';
  statutJuridique: 'PRIVE' | 'PUBLIC' | null;
  numeroAutorisation: string | null;
  dateAutorisation: string | null;
  categorieAutorisation: string | null;
  dateDeclaration: string | null;
  pieceDeposee: boolean;
  typePiece: string | null;
  taillePiece: number | null;
  dateDepot: string | null;
  autorisationVerifiee: boolean;
  dateVerification: string | null;
  pieceDemandee: boolean;
  messageCoordinateur: string | null;
  dateLimite: string | null;
}

export interface VerificationAutorisation {
  nomEtVilleConformes: boolean;
  numeroEtDateConformes: boolean;
  cachetEtSignatureLisibles: boolean;
  appelEtablissementFait: boolean;
  delegationConsulteeOuSansDoute: boolean;
}

export interface PhotoAVerifier {
  utilisateurId: number;
  nomEtablissement: string;
  ville: string | null;
  dateEnvoi: string;
}

export interface EtablissementPublic {
  id: number;
  nom: string;
  type: 'HOPITAL' | 'BANQUE_DE_SANG';
  ville: string | null;
  adresse: string | null;
  telephone: string | null;
  repere: string | null;
  horaires: string | null;
  photoMiseAJour: string | null;
  autorisationVerifiee: boolean;
  demandesOuvertes: number;
  demandesUrgentes: number;
}

export interface ConnexionRequest {
  email: string;
  motDePasse: string;
  code?: string;
}

export interface EvenementSecurite {
  id: number;
  date: string;
  action: string;
  auteur: string;
  cible: string | null;
}

export interface ProfilResponse {
  id: number;
  nom: string;
  email: string;
  role: Role;
  methodeConnexion: string;
  dateCreation: string;
  derniereConnexion: string | null;
  photoMiseAJour: string | null;
  groupeSanguin: string | null;
  groupeVerifie: boolean;
  alertesEmail: boolean;
  dateNaissance: string | null;
  dateDernierDon: string | null;
  ville: string | null;
  telephone: string | null;
  nomEtablissement: string | null;
  typeEtablissement: string | null;
  adresse: string | null;
  statutValidation: string | null;
  repere?: string | null;
  horaires?: string | null;
  photoEtablissementMiseAJour?: string | null;
  photoEtablissementValidee?: boolean;
  etablissementId?: number | null;
  autorisationVerifiee?: boolean;
}

export type Urgence = 'ELEVEE' | 'MOYENNE' | 'FAIBLE';

export interface DemandeUrgente {
  id: number;
  groupeSanguinRecherche: string;
  groupesCompatibles: string[];
  quantiteNecessaire: number;
  donneursAttendus: number;
  pochesRecueillies: number;
  donneursManquants: number;
  niveauUrgence: Urgence;
  description: string | null;
  dateCreation: string;
  dateLimite: string;
  dateCloture: string | null;
  motifCloture: 'COMPLETE' | 'EXPIREE' | 'ETABLISSEMENT' | null;
  statut: 'OUVERTE' | 'CLOTUREE';
  codePartage: string | null;
  nomEtablissement: string;
  villeEtablissement: string | null;
  adresseEtablissement: string | null;
  telephoneEtablissement: string | null;
  profilEtablissementId: number;
}

export interface DemandePublique {
  id: number;
  etablissementId: number;
  code: string;
  groupeSanguinRecherche: string;
  groupesCompatibles: string[];
  quantiteNecessaire: number;
  donneursAttendus: number;
  pochesRecueillies: number;
  donneursManquants: number;
  niveauUrgence: Urgence;
  ouverte: boolean;
  dateCreation: string;
  dateLimite: string;
  nomEtablissement: string;
  villeEtablissement: string | null;
  adresseEtablissement: string | null;
  telephoneEtablissement: string | null;
  repereEtablissement?: string | null;
  horairesEtablissement?: string | null;
  photoEtablissement?: string | null;
  autorisationVerifiee?: boolean;
}

export interface StatistiquesPubliques {
  donneurs: number;
  etablissements: number;
  pochesRecueillies: number;
  demandesOuvertes: number;
  demandesCompletees: number;
  villes: number;
  pochesCeMois: number;
  venusParPartage: number;
  delaiMedianHeures: number | null;
}

export interface ActivitePublique {
  type: 'RESERVATION' | 'DEMANDE_OUVERTE' | 'DEMANDE_COMPLETE';
  groupeSanguin: string | null;
  ville: string | null;
  code: string | null;
  date: string;
}

export interface NotificationApp {
  id: number;
  message: string;
  type: string;
  lien: string | null;
  lue: boolean;
  dateEnvoi: string;
}

export interface Etablissement {
  id: number;
  nom: string;
  type: 'HOPITAL' | 'BANQUE_DE_SANG';
  ville: string | null;
  adresse: string | null;
  telephone: string | null;
}

export interface Creneau {
  heure: string;
  placesRestantes: number;
}

export type StatutRendezVous = 'PLANIFIE' | 'CONFIRME' | 'EFFECTUE' | 'ANNULE' | 'ABSENT';

export interface RendezVous {
  id: number;
  nomDonneur: string;
  telephoneDonneur: string | null;
  groupeSanguin: string | null;
  groupeVerifie: boolean;
  profilEtablissementId: number;
  nomEtablissement: string;
  adresseEtablissement: string | null;
  villeEtablissement: string | null;
  demandeUrgenteId: number | null;
  groupeDemande: string | null;
  dateRendezVous: string;
  creneauHoraire: string;
  statut: StatutRendezVous;
}

export interface Don {
  id: number;
  dateDon: string;
  dateAnalyse: string | null;
  quantiteMl: number;
  groupeSanguin: string;
  statutValidation: 'EN_ANALYSE' | 'VALIDE' | 'INVALIDE';
  nomEtablissement: string;
  nomDonneur: string;
}

export interface PointMensuel {
  mois: string;
  valeur: number;
}

export interface TableauDeBordDonneur {
  totalDons: number;
  pochesValidees: number;
  pochesEnAnalyse: number;
  dateDernierDon: string | null;
  eligibleMaintenant: boolean;
  prochaineDateEligibilite: string | null;
  motifIneligibilite: string | null;
  demandesUrgentesActives: number;
  groupeSanguin: string | null;
  groupeVerifie: boolean;
  receveursCompatibles: string[];
  prochainRendezVous: RendezVous | null;
}

export interface StockSang {
  id: number | null;
  groupeSanguin: string;
  quantitePoches: number;
  dateMiseAJour: string | null;
}

export interface TableauDeBordEtablissement {
  stocks: StockSang[];
  stockTotal: number;
  groupesEnRupture: string[];
  demandesUrgentesActives: number;
  rendezVousAujourdhui: number;
  rendezVousSemaine: number;
  rendezVousAConfirmer: number;
  donsEnAnalyse: number;
  donsCollectesMois: number;
  donsCollectesMoisPrecedent: number;
  tauxPresence: number | null;
  donsParMois: PointMensuel[];
}

export interface TableauDeBordCoordinateur {
  totalDonneurs: number;
  donneursEligibles: number;
  totalEtablissementsActifs: number;
  etablissementsEnAttente: number;
  totalDonsReseau: number;
  demandesUrgentesOuvertes: number;
  tauxCouverture: number | null;
  delaiMedianPremierDonneur: number | null;
  donneursViaPartage: number;
  repartitionParGroupeSanguin: Record<string, number>;
  stockParGroupeSanguin: Record<string, number>;
  donsParMois: PointMensuel[];
}

export interface UtilisateurAdmin {
  id: number;
  nom: string;
  email: string;
  role: Role;
  compteActif: boolean;
  suspendu: boolean;
  methodeConnexion: string;
  dateCreation: string;
  derniereConnexion: string | null;
  statutValidationEtablissement: 'EN_ATTENTE' | 'VALIDE' | 'REJETE' | null;
  nomEtablissement: string | null;
  ville: string | null;
  telephone: string | null;
}

export const GROUPES_SANGUINS = ['A+', 'A-', 'B+', 'B-', 'AB+', 'AB-', 'O+', 'O-'];

/** Principales villes du Cameroun, proposées à la saisie ; toute autre ville reste possible. */
export const VILLES = [
  'Bafang', 'Bafia', 'Bafoussam', 'Bamenda', 'Batouri', 'Bertoua', 'Buea', 'Douala', 'Dschang', 'Ebolowa', 'Edéa',
  'Foumban', 'Garoua', 'Guider', 'Kousséri', 'Kribi', 'Kumba', 'Kumbo', 'Limbe', 'Loum', 'Maroua', 'Mbalmayo', 'Mbouda',
  'Meiganga', 'Ngaoundéré', 'Nkongsamba', 'Sangmélima', 'Tiko', 'Yagoua', 'Yaoundé'
];

export interface MessageContact {
  id: number;
  nom: string;
  email: string;
  sujet: string;
  message: string;
  dateEnvoi: string;
  traite: boolean;
}
