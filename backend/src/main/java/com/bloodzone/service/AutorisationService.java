package com.bloodzone.service;

import com.bloodzone.dto.autorisation.DossierAutorisationRequest;
import com.bloodzone.dto.autorisation.DossierAutorisationResponse;
import com.bloodzone.dto.autorisation.VerificationAutorisationRequest;
import com.bloodzone.entity.PieceAutorisation;
import com.bloodzone.entity.ProfilEtablissement;
import com.bloodzone.entity.Utilisateur;
import com.bloodzone.entity.enums.*;
import com.bloodzone.exception.RegleMetierException;
import com.bloodzone.exception.RessourceNonTrouveeException;
import com.bloodzone.repository.PieceAutorisationRepository;
import com.bloodzone.repository.ProfilEtablissementRepository;
import com.bloodzone.repository.UtilisateurRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * Aucun établissement ne publie de demande sans l'acte qui l'autorise à exercer :
 * arrêté d'autorisation du ministère de la Santé publique (privé) ou acte de création (public).
 * BloodZone ne peut pas interroger le ministère : la vérification est faite par un coordinateur.
 */
@Service
@RequiredArgsConstructor
public class AutorisationService {

    static final int OCTETS_MAX = 10 * 1024 * 1024;
    /** Délai laissé aux établissements validés avant l'obligation. */
    static final int JOURS_DELAI_EXISTANTS = 30;

    private final ProfilEtablissementRepository profilEtablissementRepository;
    private final PieceAutorisationRepository pieceAutorisationRepository;
    private final UtilisateurRepository utilisateurRepository;
    private final NotificationService notificationService;
    private final EmailService emailService;
    private final JournalService journal;
    private final Clock horloge;

    // ---------------------------------------------------------------- Dépôt par l'établissement

    @Transactional
    public void deposer(ProfilEtablissement profil, DossierAutorisationRequest req, byte[] fichier) {
        if (req == null) throw new RegleMetierException("Renseignez les informations de l'acte");
        StatutJuridique statut = statutJuridique(req.getStatutJuridique());
        if (vide(req.getNumeroAutorisation())) throw new RegleMetierException("Le numéro de l'acte est obligatoire");
        LocalDate aujourdhui = LocalDate.now(horloge);
        if (req.getDateAutorisation() == null) throw new RegleMetierException("La date de signature de l'acte est obligatoire");
        if (req.getDateAutorisation().isAfter(aujourdhui) || req.getDateAutorisation().getYear() < 1900) {
            throw new RegleMetierException("Vérifiez la date de signature de l'acte");
        }
        if (!req.isDeclarationSurHonneur()) {
            throw new RegleMetierException("Certifiez que le document est authentique et en vigueur");
        }
        String type = typeDuContenu(fichier);

        LocalDateTime maintenant = LocalDateTime.now(horloge);
        pieceAutorisationRepository.save(PieceAutorisation.builder()
                .etablissementId(profil.getId())
                .contenu(fichier)
                .typeContenu(type)
                .tailleOctets(fichier.length)
                .dateDepot(maintenant)
                .build());
        profil.setStatutJuridique(statut);
        profil.setNumeroAutorisation(req.getNumeroAutorisation().trim());
        profil.setDateAutorisation(req.getDateAutorisation());
        profil.setCategorieAutorisation(vide(req.getCategorieAutorisation()) ? null : req.getCategorieAutorisation().trim());
        profil.setDateDeclaration(maintenant);
        profil.setAutorisationVerifiee(false);
        profil.setDateVerificationAutorisation(null);
        profil.setPieceDemandee(false);
        profil.setMessageCoordinateur(null);
        profilEtablissementRepository.save(profil);

        String auteur = profil.getUtilisateur().getEmail();
        journal.noter(ActionSecurite.AUTORISATION_DEPOSEE, auteur, profil.getNomEtablissement());
        utilisateurRepository.findByRole(Role.COORDINATEUR).forEach(c -> notificationService.creer(c,
                profil.getNomEtablissement() + " (" + profil.getVille() + ") a envoyé son autorisation à vérifier.",
                TypeNotification.INFO, "/coordinateur/verifications/" + profil.getUtilisateur().getId()));
    }

    /** Le type est lu dans les premiers octets : le nom ou l'extension du fichier ne prouvent rien. */
    static String typeDuContenu(byte[] fichier) {
        if (fichier == null || fichier.length == 0) throw new RegleMetierException("Joignez la copie de l'acte");
        if (fichier.length > OCTETS_MAX) throw new RegleMetierException("Le document ne doit pas dépasser 10 Mo");
        if (commencePar(fichier, 0x25, 0x50, 0x44, 0x46, 0x2D)) return "application/pdf";
        if (commencePar(fichier, 0xFF, 0xD8, 0xFF)) return "image/jpeg";
        if (commencePar(fichier, 0x89, 0x50, 0x4E, 0x47, 0x0D, 0x0A, 0x1A, 0x0A)) return "image/png";
        throw new RegleMetierException("Format non reconnu : envoyez un PDF, une photo JPEG ou PNG");
    }

    private static boolean commencePar(byte[] fichier, int... signature) {
        if (fichier.length < signature.length) return false;
        for (int i = 0; i < signature.length; i++) {
            if ((fichier[i] & 0xFF) != signature[i]) return false;
        }
        return true;
    }

    private static StatutJuridique statutJuridique(String valeur) {
        if (valeur == null) throw new RegleMetierException("Indiquez si l'établissement est privé ou public");
        try {
            return StatutJuridique.valueOf(valeur.trim().toUpperCase());
        } catch (IllegalArgumentException e) {
            throw new RegleMetierException("Indiquez si l'établissement est privé ou public");
        }
    }

    private static boolean vide(String texte) {
        return texte == null || texte.isBlank();
    }

    // ---------------------------------------------------------------- Règle de publication

    /** Un établissement validé avant l'obligation peut publier pendant le délai, puis doit avoir envoyé sa pièce. */
    public void verifierPeutPublier(ProfilEtablissement profil) {
        if (pieceAutorisationRepository.existsById(profil.getId())) return;
        LocalDateTime limite = profil.getDateLimiteAutorisation();
        // Sans date limite : validé avant l'obligation, le délai est accordé au prochain démarrage
        if (limite != null && LocalDateTime.now(horloge).isAfter(limite)) {
            throw new RegleMetierException("Envoyez l'acte qui autorise votre établissement depuis la page « Mon dossier » pour publier de nouvelles demandes.");
        }
    }

    /** Lancé au démarrage : les établissements déjà validés reçoivent un délai, une seule fois. */
    @Transactional
    public int accorderDelaiAuxExistants() {
        LocalDateTime limite = LocalDateTime.now(horloge).plusDays(JOURS_DELAI_EXISTANTS);
        List<ProfilEtablissement> concernes = profilEtablissementRepository.findByStatutValidation(StatutValidation.VALIDE).stream()
                .filter(p -> p.getDateLimiteAutorisation() == null)
                .filter(p -> !pieceAutorisationRepository.existsById(p.getId()))
                .toList();
        concernes.forEach(p -> {
            p.setDateLimiteAutorisation(limite);
            profilEtablissementRepository.save(p);
            notificationService.creer(p.getUtilisateur(),
                    "Pour rassurer les familles, chaque établissement doit désormais envoyer l'acte qui l'autorise à exercer. Vous avez "
                            + JOURS_DELAI_EXISTANTS + " jours pour le faire.",
                    TypeNotification.INFO, "/etablissement/dossier");
        });
        return concernes.size();
    }

    // ---------------------------------------------------------------- Lecture

    @Transactional(readOnly = true)
    public DossierAutorisationResponse dossierDe(ProfilEtablissement profil) {
        return versDto(profil, pieceAutorisationRepository.resume(profil.getId()).orElse(null));
    }

    @Transactional(readOnly = true)
    public DossierAutorisationResponse dossier(Long utilisateurId) {
        return dossierDe(etablissementDe(utilisateurId));
    }

    /** Les dossiers qui attendent un coordinateur, le plus ancien d'abord. */
    @Transactional(readOnly = true)
    public List<DossierAutorisationResponse> aVerifier() {
        Map<Long, PieceAutorisationRepository.Resume> pieces = pieceAutorisationRepository.resumes().stream()
                .collect(Collectors.toMap(PieceAutorisationRepository.Resume::getEtablissementId, Function.identity()));
        return profilEtablissementRepository.findAll().stream()
                .filter(p -> p.getStatutValidation() != StatutValidation.REJETE)
                .filter(p -> !p.aAutorisationVerifiee())
                .filter(p -> !p.attendAutrePiece())
                .filter(p -> p.getUtilisateur().isCompteActif() && !p.getUtilisateur().estSuspendu())
                .filter(p -> pieces.containsKey(p.getId()))
                .map(p -> versDto(p, pieces.get(p.getId())))
                .sorted(Comparator.comparing(DossierAutorisationResponse::getDateDepot))
                .toList();
    }

    /** Chaque ouverture du document est inscrite au journal, avec le nom du coordinateur. */
    @Transactional(readOnly = true)
    public PieceAutorisation ouvrirPiece(Utilisateur coordinateur, Long utilisateurId) {
        ProfilEtablissement profil = etablissementDe(utilisateurId);
        PieceAutorisation piece = pieceAutorisationRepository.findById(profil.getId())
                .orElseThrow(() -> new RessourceNonTrouveeException("Aucun document déposé"));
        journal.noter(ActionSecurite.AUTORISATION_CONSULTEE, coordinateur.getEmail(), profil.getNomEtablissement());
        return piece;
    }

    // ---------------------------------------------------------------- Décisions du coordinateur

    @Transactional
    public void valider(Utilisateur coordinateur, Long utilisateurId, VerificationAutorisationRequest controles) {
        if (controles == null || !controles.complete()) {
            throw new RegleMetierException("Les cinq points doivent être vérifiés avant de valider");
        }
        ProfilEtablissement profil = etablissementDe(utilisateurId);
        if (!pieceAutorisationRepository.existsById(profil.getId())) {
            throw new RegleMetierException("Cet établissement n'a pas encore envoyé son autorisation");
        }
        if (profil.getStatutValidation() == StatutValidation.REJETE) {
            throw new RegleMetierException("Ce dossier a été refusé");
        }
        boolean nouveau = profil.getStatutValidation() != StatutValidation.VALIDE;
        profil.setStatutValidation(StatutValidation.VALIDE);
        profil.setAutorisationVerifiee(true);
        profil.setDateVerificationAutorisation(LocalDateTime.now(horloge));
        profil.setPieceDemandee(false);
        profil.setMessageCoordinateur(null);
        profilEtablissementRepository.save(profil);
        journal.noter(ActionSecurite.AUTORISATION_VERIFIEE, coordinateur.getEmail(), profil.getNomEtablissement());
        if (nouveau) journal.noter(ActionSecurite.ETABLISSEMENT_VALIDE, coordinateur.getEmail(), profil.getNomEtablissement());

        Utilisateur compte = profil.getUtilisateur();
        String message = nouveau
                ? "Bienvenue ! Votre établissement est validé. Commencez par saisir votre stock de sang."
                : "Votre autorisation a été vérifiée. Le badge « Autorisation vérifiée » apparaît sur vos demandes.";
        notificationService.creer(compte, message, TypeNotification.INFO, nouveau ? "/etablissement/stock" : "/etablissement/dossier");
        emailService.envoyerMessage(compte.getEmail(), compte.getNom(),
                nouveau ? "Votre établissement est validé" : "Votre autorisation est vérifiée", message,
                "Ouvrir BloodZone", "/connexion", TypeEmail.DOSSIER_ETABLISSEMENT);
    }

    @Transactional
    public void demanderAutrePiece(Utilisateur coordinateur, Long utilisateurId, String message) {
        ProfilEtablissement profil = etablissementDe(utilisateurId);
        if (profil.getStatutValidation() == StatutValidation.REJETE) throw new RegleMetierException("Ce dossier a été refusé");
        profil.setPieceDemandee(true);
        profil.setAutorisationVerifiee(false);
        profil.setMessageCoordinateur(message.trim());
        profilEtablissementRepository.save(profil);
        journal.noter(ActionSecurite.AUTORISATION_PIECE_DEMANDEE, coordinateur.getEmail(), profil.getNomEtablissement());

        Utilisateur compte = profil.getUtilisateur();
        notificationService.creer(compte, "Le coordinateur a besoin d'une autre pièce : " + message.trim(),
                TypeNotification.INFO, "/etablissement/dossier");
        emailService.envoyerMessage(compte.getEmail(), compte.getNom(), "Une autre pièce est nécessaire",
                "Le coordinateur qui vérifie votre dossier vous écrit : « " + message.trim()
                        + " » Connectez-vous pour envoyer le document demandé.",
                "Envoyer la pièce", "/connexion", TypeEmail.DOSSIER_ETABLISSEMENT);
    }

    @Transactional
    public void refuser(Utilisateur coordinateur, Long utilisateurId, String message) {
        ProfilEtablissement profil = etablissementDe(utilisateurId);
        if (profil.getStatutValidation() == StatutValidation.VALIDE) {
            throw new RegleMetierException("Cet établissement est déjà validé. Suspendez son compte si nécessaire.");
        }
        profil.setStatutValidation(StatutValidation.REJETE);
        profil.setPieceDemandee(false);
        profil.setMessageCoordinateur(message.trim());
        profilEtablissementRepository.save(profil);
        journal.noter(ActionSecurite.ETABLISSEMENT_REFUSE, coordinateur.getEmail(), profil.getNomEtablissement());

        Utilisateur compte = profil.getUtilisateur();
        emailService.envoyerMessage(compte.getEmail(), compte.getNom(), "Votre établissement n'a pas été accepté",
                "Votre demande d'inscription n'a pas été acceptée. Motif : « " + message.trim()
                        + " » Pour toute question, écrivez-nous depuis la page Contact.",
                "Nous contacter", "/contact", TypeEmail.DOSSIER_ETABLISSEMENT);
    }

    // ---------------------------------------------------------------- Outils

    private ProfilEtablissement etablissementDe(Long utilisateurId) {
        return profilEtablissementRepository.findByUtilisateurId(utilisateurId)
                .orElseThrow(() -> new RessourceNonTrouveeException("Établissement introuvable"));
    }

    private DossierAutorisationResponse versDto(ProfilEtablissement p, PieceAutorisationRepository.Resume piece) {
        Utilisateur u = p.getUtilisateur();
        return DossierAutorisationResponse.builder()
                .utilisateurId(u.getId())
                .nomEtablissement(p.getNomEtablissement())
                .typeEtablissement(p.getTypeEtablissement().name())
                .ville(p.getVille())
                .adresse(p.getAdresse())
                .telephone(p.getTelephone())
                .responsable(u.getNom())
                .email(u.getEmail())
                .dateInscription(u.getDateCreation())
                .statutValidation(p.getStatutValidation().name())
                .statutJuridique(p.getStatutJuridique() == null ? null : p.getStatutJuridique().name())
                .numeroAutorisation(p.getNumeroAutorisation())
                .dateAutorisation(p.getDateAutorisation())
                .categorieAutorisation(p.getCategorieAutorisation())
                .dateDeclaration(p.getDateDeclaration())
                .pieceDeposee(piece != null)
                .typePiece(piece == null ? null : piece.getTypeContenu())
                .taillePiece(piece == null ? null : piece.getTailleOctets())
                .dateDepot(piece == null ? null : piece.getDateDepot())
                .autorisationVerifiee(p.aAutorisationVerifiee())
                .dateVerification(p.getDateVerificationAutorisation())
                .pieceDemandee(p.attendAutrePiece())
                .messageCoordinateur(p.getMessageCoordinateur())
                .dateLimite(p.getDateLimiteAutorisation())
                .build();
    }
}
