package com.bloodzone.service;

import com.bloodzone.dto.auth.MessageResponse;
import com.bloodzone.dto.compte.SuppressionCompteRequest;
import com.bloodzone.entity.ProfilDonneur;
import com.bloodzone.entity.RendezVousDon;
import com.bloodzone.entity.Utilisateur;
import com.bloodzone.entity.enums.ActionSecurite;
import com.bloodzone.entity.enums.MethodeConnexion;
import com.bloodzone.entity.enums.Role;
import com.bloodzone.exception.RegleMetierException;
import com.bloodzone.repository.HistoriqueEmailRepository;
import com.bloodzone.repository.ProfilDonneurRepository;
import com.bloodzone.repository.RendezVousDonRepository;
import com.bloodzone.repository.UtilisateurRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.LocalDate;
import java.util.UUID;

/**
 * Suppression d'un compte donneur.
 * Les informations personnelles sont effacées. Les dons déjà faits restent, rattachés à un compte anonyme :
 * l'hôpital doit pouvoir retrouver l'historique d'une poche, sans savoir à qui elle appartenait.
 */
@Service
@RequiredArgsConstructor
public class CompteService {

    static final String MOT_CONFIRMATION = "SUPPRIMER";

    private final UtilisateurRepository utilisateurRepository;
    private final RendezVousDonRepository rendezVousDonRepository;
    private final ProfilDonneurRepository profilDonneurRepository;
    private final HistoriqueEmailRepository historiqueEmailRepository;
    private final DonneurService donneurService;
    private final PhotoService photoService;
    private final JournalService journal;
    private final PasswordEncoder passwordEncoder;
    private final Clock horloge;

    @Transactional
    public MessageResponse supprimer(Utilisateur courant, SuppressionCompteRequest req) {
        Utilisateur utilisateur = utilisateurRepository.findById(courant.getId()).orElseThrow();
        if (utilisateur.getRole() != Role.DONNEUR) {
            throw new RegleMetierException("Pour fermer ce type de compte, écrivez au coordinateur depuis la page Contact.");
        }
        if (req == null || !MOT_CONFIRMATION.equals(req.getConfirmation() == null ? null : req.getConfirmation().trim())) {
            throw new RegleMetierException("Tapez SUPPRIMER pour confirmer.");
        }
        if (utilisateur.getMethodeConnexion() == MethodeConnexion.EMAIL
                && (req.getMotDePasse() == null || !passwordEncoder.matches(req.getMotDePasse(), utilisateur.getMotDePasse()))) {
            throw new RegleMetierException("Mot de passe incorrect.");
        }

        // Les rendez-vous à venir sont annulés et l'hôpital est prévenu
        ProfilDonneur profil = profilDonneurRepository.findByUtilisateur(utilisateur).orElse(null);
        if (profil != null) {
            LocalDate aujourdhui = LocalDate.now(horloge);
            rendezVousDonRepository.findByProfilDonneurOrderByDateRendezVousDesc(profil).stream()
                    .filter(r -> SuiviDemandeService.A_VENIR.contains(r.getStatut()))
                    .filter(r -> !r.getDateRendezVous().isBefore(aujourdhui))
                    .map(RendezVousDon::getId)
                    .toList()
                    .forEach(id -> donneurService.annulerRendezVous(utilisateur, id));
            profil.setDateNaissance(null);
            profil.setVille(null);
            profil.setTelephone(null);
            profil.setAlertesEmail(false);
        }

        photoService.supprimer(utilisateur);
        historiqueEmailRepository.deleteByDestinataireIgnoreCase(utilisateur.getEmail());
        utilisateur.getNotifications().clear();
        utilisateur.getCodesActivation().clear();

        utilisateur.setNom("Compte supprimé");
        utilisateur.setEmail("supprime-" + utilisateur.getId() + "-" + UUID.randomUUID() + "@compte-supprime.invalid");
        utilisateur.setMotDePasse(passwordEncoder.encode(UUID.randomUUID().toString()));
        utilisateur.setMethodeConnexion(MethodeConnexion.EMAIL);
        utilisateur.setCompteActif(false);
        utilisateur.setSuspendu(true);
        utilisateur.revoquerSessions();
        utilisateurRepository.save(utilisateur);

        journal.noter(ActionSecurite.COMPTE_SUPPRIME, "compte n°" + utilisateur.getId(), null);
        return new MessageResponse("Votre compte a été supprimé. Merci pour vos dons.");
    }
}
