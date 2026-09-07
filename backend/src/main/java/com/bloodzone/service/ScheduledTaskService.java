package com.bloodzone.service;

import com.bloodzone.entity.DemandeUrgente;
import com.bloodzone.entity.ProfilDonneur;
import com.bloodzone.entity.enums.StatutDemande;
import com.bloodzone.entity.enums.TypeNotification;
import com.bloodzone.repository.DemandeUrgenteRepository;
import com.bloodzone.repository.ProfilDonneurRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

/**
 * Tâches planifiées exécutées automatiquement côté serveur, sans action de l'utilisateur :
 * 1) recalcul quotidien de l'éligibilité des donneurs,
 * 2) clôture automatique des demandes urgentes dont la date limite est dépassée.
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class ScheduledTaskService {

    private static final long DELAI_ELIGIBILITE_JOURS = 90;

    private final ProfilDonneurRepository profilDonneurRepository;
    private final DemandeUrgenteRepository demandeUrgenteRepository;
    private final NotificationService notificationService;

    @Scheduled(cron = "0 0 3 * * *")
    @Transactional
    public void recalculerEligibiliteDonneurs() {
        List<ProfilDonneur> donneurs = profilDonneurRepository.findAll();
        LocalDate aujourdHui = LocalDate.now();
        int redevenusEligibles = 0;

        for (ProfilDonneur donneur : donneurs) {
            if (donneur.getDateDernierDon() == null) continue;
            LocalDate dateEligibilite = donneur.getDateDernierDon().plusDays(DELAI_ELIGIBILITE_JOURS);
            if (dateEligibilite.isEqual(aujourdHui)) {
                notificationService.creer(donneur.getUtilisateur(),
                        "Bonne nouvelle : vous êtes de nouveau éligible pour donner votre sang !",
                        TypeNotification.ELIGIBILITE);
                redevenusEligibles++;
            }
        }
        log.info("Tâche planifiée — recalcul d'éligibilité : {} donneur(s) redevenu(s) éligible(s)", redevenusEligibles);
    }

    @Scheduled(cron = "0 0 3 * * *")
    @Transactional
    public void cloturerDemandesUrgentesExpirees() {
        List<DemandeUrgente> demandesExpirees =
                demandeUrgenteRepository.findByStatutAndDateLimiteBefore(StatutDemande.OUVERTE, LocalDateTime.now());

        for (DemandeUrgente demande : demandesExpirees) {
            demande.setStatut(StatutDemande.CLOTUREE);
        }
        demandeUrgenteRepository.saveAll(demandesExpirees);
        log.info("Tâche planifiée — clôture automatique : {} demande(s) urgente(s) clôturée(s)", demandesExpirees.size());
    }
}
