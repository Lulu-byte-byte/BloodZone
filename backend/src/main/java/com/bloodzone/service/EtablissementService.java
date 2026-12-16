package com.bloodzone.service;

import com.bloodzone.dto.donneur.DemandeUrgenteResponse;
import com.bloodzone.dto.donneur.RendezVousResponse;
import com.bloodzone.dto.etablissement.*;
import com.bloodzone.entity.*;
import com.bloodzone.entity.enums.*;
import com.bloodzone.exception.RegleMetierException;
import com.bloodzone.exception.RessourceNonTrouveeException;
import com.bloodzone.repository.*;
import com.bloodzone.service.ProfilService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.TemporalAdjusters;
import java.util.List;

@Service
@RequiredArgsConstructor
public class EtablissementService {

    private final ProfilEtablissementRepository profilEtablissementRepository;
    private final StockSangRepository stockSangRepository;
    private final DemandeUrgenteRepository demandeUrgenteRepository;
    private final RendezVousDonRepository rendezVousDonRepository;
    private final DonRepository donRepository;
    private final NotificationService notificationService;

    private ProfilEtablissement profilDe(Utilisateur utilisateur) {
        return profilEtablissementRepository.findByUtilisateur(utilisateur)
                .orElseThrow(() -> new RessourceNonTrouveeException("Profil établissement introuvable"));
    }

    public TableauDeBordEtablissementResponse tableauDeBord(Utilisateur utilisateur) {
        ProfilEtablissement profil = profilDe(utilisateur);

        List<StockSangResponse> stocks = stockSangRepository.findByProfilEtablissement(profil).stream()
                .map(s -> StockSangResponse.builder()
                        .id(s.getId())
                        .groupeSanguin(s.getGroupeSanguin().getLibelle())
                        .quantitePoches(s.getQuantitePoches())
                        .dateMiseAJour(s.getDateMiseAJour())
                        .build())
                .toList();

        long demandesActives = demandeUrgenteRepository.countByProfilEtablissementAndStatut(profil, StatutDemande.OUVERTE);

        LocalDate lundi = LocalDate.now().with(TemporalAdjusters.previousOrSame(java.time.DayOfWeek.MONDAY));
        LocalDate dimanche = lundi.plusDays(6);
        long rdvSemaine = rendezVousDonRepository.countByProfilEtablissementAndDateRendezVousBetween(profil, lundi, dimanche);

        LocalDate premierJourMois = LocalDate.now().withDayOfMonth(1);
        LocalDate dernierJourMois = LocalDate.now().withDayOfMonth(LocalDate.now().lengthOfMonth());
        long donsMois = donRepository.countByProfilEtablissementAndDateDonBetween(profil, premierJourMois, dernierJourMois);

        return TableauDeBordEtablissementResponse.builder()
                .stocks(stocks)
                .demandesUrgentesActives(demandesActives)
                .rendezVousSemaine(rdvSemaine)
                .donsCollectesMois(donsMois)
                .build();
    }

    public List<StockSangResponse> consulterStock(Utilisateur utilisateur) {
        ProfilEtablissement profil = profilDe(utilisateur);
        return stockSangRepository.findByProfilEtablissement(profil).stream()
                .map(s -> StockSangResponse.builder()
                        .id(s.getId())
                        .groupeSanguin(s.getGroupeSanguin().getLibelle())
                        .quantitePoches(s.getQuantitePoches())
                        .dateMiseAJour(s.getDateMiseAJour())
                        .build())
                .toList();
    }

    @Transactional
    public StockSangResponse mettreAJourStock(Utilisateur utilisateur, String groupeSanguinStr, StockSangUpdateRequest req) {
        ProfilEtablissement profil = profilDe(utilisateur);
        GroupeSanguin groupe = ProfilService.mapGroupeSanguin(groupeSanguinStr);

        StockSang stock = stockSangRepository.findByProfilEtablissementAndGroupeSanguin(profil, groupe)
                .orElse(StockSang.builder().profilEtablissement(profil).groupeSanguin(groupe).quantitePoches(0).build());

        stock.setQuantitePoches(req.getQuantitePoches());
        stock.setDateMiseAJour(LocalDateTime.now());
        stock = stockSangRepository.save(stock);

        return StockSangResponse.builder()
                .id(stock.getId())
                .groupeSanguin(stock.getGroupeSanguin().getLibelle())
                .quantitePoches(stock.getQuantitePoches())
                .dateMiseAJour(stock.getDateMiseAJour())
                .build();
    }

    public List<DemandeUrgenteResponse> mesDemandesUrgentes(Utilisateur utilisateur) {
        ProfilEtablissement profil = profilDe(utilisateur);
        return demandeUrgenteRepository.findByProfilEtablissement(profil).stream()
                .map(d -> DemandeUrgenteResponse.builder()
                        .id(d.getId())
                        .groupeSanguinRecherche(d.getGroupeSanguinRecherche().getLibelle())
                        .quantiteNecessaire(d.getQuantiteNecessaire())
                        .niveauUrgence(d.getNiveauUrgence().name())
                        .description(d.getDescription())
                        .dateCreation(d.getDateCreation())
                        .dateLimite(d.getDateLimite())
                        .statut(d.getStatut().name())
                        .nomEtablissement(profil.getNomEtablissement())
                        .villeEtablissement(profil.getVille())
                        .profilEtablissementId(profil.getId())
                        .build())
                .toList();
    }

    @Transactional
    public DemandeUrgenteResponse publierDemandeUrgente(Utilisateur utilisateur, DemandeUrgenteCreateRequest req) {
        ProfilEtablissement profil = profilDe(utilisateur);

        DemandeUrgente demande = DemandeUrgente.builder()
                .profilEtablissement(profil)
                .groupeSanguinRecherche(ProfilService.mapGroupeSanguin(req.getGroupeSanguinRecherche()))
                .quantiteNecessaire(req.getQuantiteNecessaire())
                .niveauUrgence(NiveauUrgence.valueOf(req.getNiveauUrgence()))
                .description(req.getDescription())
                .dateCreation(LocalDateTime.now())
                .dateLimite(req.getDateLimite())
                .statut(StatutDemande.OUVERTE)
                .build();
        demande = demandeUrgenteRepository.save(demande);

        return DemandeUrgenteResponse.builder()
                .id(demande.getId())
                .groupeSanguinRecherche(demande.getGroupeSanguinRecherche().getLibelle())
                .quantiteNecessaire(demande.getQuantiteNecessaire())
                .niveauUrgence(demande.getNiveauUrgence().name())
                .description(demande.getDescription())
                .dateCreation(demande.getDateCreation())
                .dateLimite(demande.getDateLimite())
                .statut(demande.getStatut().name())
                .nomEtablissement(profil.getNomEtablissement())
                .villeEtablissement(profil.getVille())
                .profilEtablissementId(profil.getId())
                .build();
    }

    @Transactional
    public void cloturerDemandeUrgente(Utilisateur utilisateur, Long demandeId) {
        ProfilEtablissement profil = profilDe(utilisateur);
        DemandeUrgente demande = demandeUrgenteRepository.findById(demandeId)
                .orElseThrow(() -> new RessourceNonTrouveeException("Demande introuvable"));

        if (!demande.getProfilEtablissement().getId().equals(profil.getId())) {
            throw new RegleMetierException("Cette demande n'appartient pas à votre établissement");
        }

        demande.setStatut(StatutDemande.CLOTUREE);
        demandeUrgenteRepository.save(demande);
    }

    public List<RendezVousResponse> listerRendezVous(Utilisateur utilisateur) {
        ProfilEtablissement profil = profilDe(utilisateur);
        return rendezVousDonRepository.findByProfilEtablissement(profil).stream()
                .map(rdv -> RendezVousResponse.builder()
                        .id(rdv.getId())
                        .nomDonneur(rdv.getProfilDonneur().getUtilisateur().getNom())
                        .nomEtablissement(rdv.getProfilEtablissement().getNomEtablissement())
                        .dateRendezVous(rdv.getDateRendezVous())
                        .creneauHoraire(rdv.getCreneauHoraire())
                        .statut(rdv.getStatut().name())
                        .build())
                .toList();
    }

    @Transactional
    public RendezVousResponse confirmerRendezVous(Utilisateur utilisateur, Long rendezVousId, RendezVousConfirmerRequest req) {
        ProfilEtablissement profil = profilDe(utilisateur);
        RendezVousDon rdv = rendezVousDonRepository.findById(rendezVousId)
                .orElseThrow(() -> new RessourceNonTrouveeException("Rendez-vous introuvable"));

        if (!rdv.getProfilEtablissement().getId().equals(profil.getId())) {
            throw new RegleMetierException("Ce rendez-vous n'appartient pas à votre établissement");
        }

        rdv.setStatut(StatutRendezVous.valueOf(req.getStatut()));
        rdv = rendezVousDonRepository.save(rdv);

        return RendezVousResponse.builder()
                .id(rdv.getId())
                .nomDonneur(rdv.getProfilDonneur().getUtilisateur().getNom())
                .nomEtablissement(rdv.getProfilEtablissement().getNomEtablissement())
                .dateRendezVous(rdv.getDateRendezVous())
                .creneauHoraire(rdv.getCreneauHoraire())
                .statut(rdv.getStatut().name())
                .build();
    }

    @Transactional
    public void enregistrerDon(Utilisateur utilisateur, DonCreateRequest req) {
        ProfilEtablissement profil = profilDe(utilisateur);
        RendezVousDon rdv = rendezVousDonRepository.findById(req.getRendezVousId())
                .orElseThrow(() -> new RessourceNonTrouveeException("Rendez-vous introuvable"));

        if (!rdv.getProfilEtablissement().getId().equals(profil.getId())) {
            throw new RegleMetierException("Ce rendez-vous n'appartient pas à votre établissement");
        }

        ProfilDonneur donneur = rdv.getProfilDonneur();
        GroupeSanguin groupe = donneur.getGroupeSanguin();
        if (groupe == null) {
            // Ne jamais supposer un groupe : une poche mal étiquetée met un patient en danger
            throw new RegleMetierException("Groupe sanguin du donneur inconnu : il doit être renseigné dans son profil avant d'enregistrer le don");
        }

        Don don = Don.builder()
                .rendezVous(rdv)
                .profilDonneur(donneur)
                .profilEtablissement(profil)
                .dateDon(LocalDate.now())
                .quantiteMl(req.getQuantiteMl())
                .groupeSanguin(groupe)
                .statutValidation(StatutValidationDon.VALIDE)
                .build();
        donRepository.save(don);

        rdv.setStatut(StatutRendezVous.EFFECTUE);
        rendezVousDonRepository.save(rdv);

        donneur.setDateDernierDon(LocalDate.now());

        // Mise à jour du stock : on ajoute une poche pour ce groupe sanguin
        StockSang stock = stockSangRepository.findByProfilEtablissementAndGroupeSanguin(profil, groupe)
                .orElse(StockSang.builder().profilEtablissement(profil).groupeSanguin(groupe).quantitePoches(0).build());
        stock.setQuantitePoches(stock.getQuantitePoches() + 1);
        stock.setDateMiseAJour(LocalDateTime.now());
        stockSangRepository.save(stock);

        notificationService.creer(donneur.getUtilisateur(),
                "Merci pour votre don ! Il a bien été enregistré par " + profil.getNomEtablissement() + ".",
                TypeNotification.INFO);
    }
}
