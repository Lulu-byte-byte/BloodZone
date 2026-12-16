package com.bloodzone.service;

import com.bloodzone.dto.donneur.DemandeUrgenteResponse;
import com.bloodzone.entity.DemandeUrgente;
import com.bloodzone.entity.ProfilEtablissement;
import com.bloodzone.entity.RendezVousDon;
import com.bloodzone.entity.enums.GroupeSanguin;
import com.bloodzone.entity.enums.MotifCloture;
import com.bloodzone.entity.enums.StatutDemande;
import com.bloodzone.entity.enums.StatutRendezVous;
import com.bloodzone.entity.enums.StatutValidationDon;
import com.bloodzone.entity.enums.TypeNotification;
import com.bloodzone.repository.DemandeUrgenteRepository;
import com.bloodzone.repository.RendezVousDonRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.Clock;
import java.time.LocalDateTime;
import java.util.EnumSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

/** Compte les donneurs et les poches d'une demande, et décide de sa clôture. */
@Service
@RequiredArgsConstructor
public class SuiviDemandeService {

    /** Rendez-vous qui occupent une place. */
    public static final Set<StatutRendezVous> A_VENIR = EnumSet.of(StatutRendezVous.PLANIFIE, StatutRendezVous.CONFIRME);

    private final RendezVousDonRepository rendezVousDonRepository;
    private final DemandeUrgenteRepository demandeUrgenteRepository;
    private final NotificationService notificationService;
    private final Clock horloge;

    public record Avancement(int necessaires, int attendus, int recueillies) {
        public int manquants() {
            return Math.max(0, necessaires - attendus - recueillies);
        }
    }

    public Avancement avancement(DemandeUrgente demande) {
        return calculer(demande, rendezVousDonRepository.findByDemandeUrgenteIn(List.of(demande)));
    }

    private Avancement calculer(DemandeUrgente demande, List<RendezVousDon> rendezVous) {
        int attendus = 0;
        int recueillies = 0;
        for (RendezVousDon rdv : rendezVous) {
            if (A_VENIR.contains(rdv.getStatut())) {
                attendus++;
            } else if (rdv.getDon() != null && rdv.getDon().getStatutValidation() != StatutValidationDon.INVALIDE) {
                recueillies++;
            }
        }
        return new Avancement(demande.getQuantiteNecessaire(), attendus, recueillies);
    }

    public boolean estOuverte(DemandeUrgente demande) {
        return demande.getStatut() == StatutDemande.OUVERTE && demande.getDateLimite().isAfter(LocalDateTime.now(horloge));
    }

    /** Une seule requête pour toutes les demandes de la liste. */
    public List<DemandeUrgenteResponse> versDto(List<DemandeUrgente> demandes) {
        if (demandes.isEmpty()) return List.of();
        Map<Long, List<RendezVousDon>> parDemande = rendezVousDonRepository.findByDemandeUrgenteIn(demandes).stream()
                .collect(Collectors.groupingBy(r -> r.getDemandeUrgente().getId()));
        return demandes.stream()
                .map(d -> versDto(d, calculer(d, parDemande.getOrDefault(d.getId(), List.of()))))
                .toList();
    }

    public DemandeUrgenteResponse versDto(DemandeUrgente demande) {
        return versDto(demande, avancement(demande));
    }

    private DemandeUrgenteResponse versDto(DemandeUrgente d, Avancement a) {
        ProfilEtablissement e = d.getProfilEtablissement();
        return DemandeUrgenteResponse.builder()
                .id(d.getId())
                .groupeSanguinRecherche(d.getGroupeSanguinRecherche().getLibelle())
                .groupesCompatibles(d.getGroupeSanguinRecherche().donneursCompatibles().stream().map(GroupeSanguin::getLibelle).toList())
                .quantiteNecessaire(d.getQuantiteNecessaire())
                .donneursAttendus(a.attendus())
                .pochesRecueillies(a.recueillies())
                .donneursManquants(a.manquants())
                .niveauUrgence(d.getNiveauUrgence().name())
                .description(d.getDescription())
                .dateCreation(d.getDateCreation())
                .dateLimite(d.getDateLimite())
                .dateCloture(d.getDateCloture())
                .motifCloture(d.getMotifCloture() != null ? d.getMotifCloture().name() : null)
                .statut(estOuverte(d) ? StatutDemande.OUVERTE.name() : StatutDemande.CLOTUREE.name())
                .codePartage(d.getCodePartage())
                .nomEtablissement(e.getNomEtablissement())
                .villeEtablissement(e.getVille())
                .adresseEtablissement(e.getAdresse())
                .telephoneEtablissement(e.getTelephone())
                .profilEtablissementId(e.getId())
                .build();
    }

    /** À appeler après chaque don ou résultat d'analyse. */
    public void actualiser(DemandeUrgente demande) {
        if (demande == null) return;
        Avancement a = avancement(demande);
        boolean complete = a.recueillies() >= a.necessaires();
        if (complete && demande.getStatut() == StatutDemande.OUVERTE) {
            cloturer(demande, MotifCloture.COMPLETE);
            notificationService.creer(demande.getProfilEtablissement().getUtilisateur(),
                    "Demande " + demande.getGroupeSanguinRecherche().getLibelle() + " complète : "
                            + a.recueillies() + " poche(s) recueillie(s).",
                    TypeNotification.DEMANDE_URGENTE, "/etablissement/demandes");
        } else if (!complete && demande.getMotifCloture() == MotifCloture.COMPLETE
                && demande.getDateLimite().isAfter(LocalDateTime.now(horloge))) {
            // Une poche écartée par les analyses : il manque de nouveau quelqu'un
            demande.setStatut(StatutDemande.OUVERTE);
            demande.setDateCloture(null);
            demande.setMotifCloture(null);
            demandeUrgenteRepository.save(demande);
            notificationService.creer(demande.getProfilEtablissement().getUtilisateur(),
                    "Demande " + demande.getGroupeSanguinRecherche().getLibelle()
                            + " rouverte : une poche n'a pas pu être retenue.",
                    TypeNotification.DEMANDE_URGENTE, "/etablissement/demandes");
        }
    }

    public void cloturer(DemandeUrgente demande, MotifCloture motif) {
        demande.setStatut(StatutDemande.CLOTUREE);
        demande.setMotifCloture(motif);
        demande.setDateCloture(LocalDateTime.now(horloge));
        demandeUrgenteRepository.save(demande);
    }
}
