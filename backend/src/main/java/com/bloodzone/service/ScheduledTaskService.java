package com.bloodzone.service;

import com.bloodzone.entity.DemandeUrgente;
import com.bloodzone.entity.ProfilDonneur;
import com.bloodzone.entity.RendezVousDon;
import com.bloodzone.entity.enums.MotifCloture;
import com.bloodzone.entity.enums.StatutDemande;
import com.bloodzone.entity.enums.StatutRendezVous;
import com.bloodzone.entity.enums.TypeNotification;
import com.bloodzone.repository.DemandeUrgenteRepository;
import com.bloodzone.repository.ProfilDonneurRepository;
import com.bloodzone.repository.RendezVousDonRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

/** Les heures suivent le fuseau de l'application. Rien n'en dépend pour l'affichage : une demande expirée est close dès sa date limite. */
@Service
@RequiredArgsConstructor
@Slf4j
public class ScheduledTaskService {

    private final ProfilDonneurRepository profilDonneurRepository;
    private final DemandeUrgenteRepository demandeUrgenteRepository;
    private final RendezVousDonRepository rendezVousDonRepository;
    private final NotificationService notificationService;
    private final EligibiliteService eligibiliteService;
    private final SuiviDemandeService suiviDemandeService;
    private final Clock horloge;

    @Scheduled(cron = "0 0 7 * * *", zone = "${app.fuseau-horaire}")
    @Transactional
    public void prevenirDonneursDeNouveauEligibles() {
        LocalDate aujourdhui = LocalDate.now(horloge);
        List<ProfilDonneur> donneurs = profilDonneurRepository.findAll().stream()
                .filter(d -> aujourdhui.equals(eligibiliteService.prochainDonPossible(d)))
                .filter(d -> d.getUtilisateur().peutSeConnecter() && eligibiliteService.aujourdhui(d).eligible())
                .toList();
        donneurs.forEach(d -> notificationService.creer(d.getUtilisateur(),
                "Vous pouvez de nouveau donner votre sang. Un don régulier évite à une famille de chercher dans l'urgence.",
                TypeNotification.ELIGIBILITE, "/donneur/rendez-vous"));
        log.info("{} donneur(s) de nouveau éligible(s)", donneurs.size());
    }

    @Scheduled(cron = "0 */15 * * * *")
    @Transactional
    public void cloturerDemandesExpirees() {
        List<DemandeUrgente> expirees = demandeUrgenteRepository
                .findByStatutAndDateLimiteBefore(StatutDemande.OUVERTE, LocalDateTime.now(horloge));
        expirees.forEach(d -> {
            int manquants = suiviDemandeService.avancement(d).manquants();
            suiviDemandeService.cloturer(d, MotifCloture.EXPIREE);
            if (manquants > 0) {
                notificationService.creer(d.getProfilEtablissement().getUtilisateur(),
                        "Votre demande " + d.getGroupeSanguinRecherche().getLibelle() + " a expiré : il manquait encore "
                                + manquants + " donneur(s).",
                        TypeNotification.DEMANDE_URGENTE, "/etablissement/demandes");
            }
        });
    }

    /** Un rendez-vous jamais traité ne doit pas occuper une place pour toujours. */
    @Scheduled(cron = "0 30 2 * * *", zone = "${app.fuseau-horaire}")
    @Transactional
    public void classerRendezVousPasses() {
        List<RendezVousDon> passes = rendezVousDonRepository
                .findByStatutInAndDateRendezVousBefore(SuiviDemandeService.A_VENIR, LocalDate.now(horloge).minusDays(2));
        passes.forEach(r -> r.setStatut(r.getStatut() == StatutRendezVous.CONFIRME ? StatutRendezVous.ABSENT : StatutRendezVous.ANNULE));
        rendezVousDonRepository.saveAll(passes);
    }
}
