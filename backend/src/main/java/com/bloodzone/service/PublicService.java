package com.bloodzone.service;

import com.bloodzone.dto.commun.ActivitePubliqueResponse;
import com.bloodzone.dto.commun.DemandePubliqueResponse;
import com.bloodzone.dto.commun.StatistiquesPubliquesResponse;
import com.bloodzone.dto.commun.EtablissementPublicResponse;
import com.bloodzone.entity.DemandeUrgente;
import com.bloodzone.entity.enums.NiveauUrgence;
import java.util.Map;
import java.util.Objects;
import java.util.function.Function;
import java.util.stream.Collectors;
import com.bloodzone.dto.donneur.DemandeUrgenteResponse;
import com.bloodzone.entity.ProfilEtablissement;
import com.bloodzone.entity.enums.MotifCloture;
import com.bloodzone.entity.enums.Role;
import com.bloodzone.entity.enums.StatutRendezVous;
import com.bloodzone.entity.enums.StatutDemande;
import com.bloodzone.entity.enums.StatutValidation;
import com.bloodzone.entity.enums.StatutValidationDon;
import com.bloodzone.exception.RessourceNonTrouveeException;
import com.bloodzone.repository.*;
import com.bloodzone.entity.Utilisateur;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.Duration;
import java.time.LocalDate;
import java.util.ArrayList;
import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;

/** Ce que voit une personne non connectée. Jamais le nom d'un patient ni d'un donneur. */
@Service
@RequiredArgsConstructor
public class PublicService {

    private final DemandeUrgenteRepository demandeUrgenteRepository;
    private final UtilisateurRepository utilisateurRepository;
    private final ProfilEtablissementRepository profilEtablissementRepository;
    private final DonRepository donRepository;
    private final RendezVousDonRepository rendezVousDonRepository;
    private final SuiviDemandeService suiviDemandeService;
    private final PhotoEtablissementService photoEtablissementService;
    private final Clock horloge;

    static final int DEMANDES_AFFICHEES = 6;

    @Transactional(readOnly = true)
    public DemandePubliqueResponse demande(String code) {
        DemandeUrgenteResponse d = demandeUrgenteRepository.findByCodePartage(code.toUpperCase(Locale.ROOT))
                .filter(x -> x.getProfilEtablissement().getUtilisateur().peutSeConnecter())
                .map(suiviDemandeService::versDto)
                .orElseThrow(() -> new RessourceNonTrouveeException("Cette demande n'existe pas ou n'est plus disponible"));
        return enrichir(List.of(versPublic(d))).get(0);
    }

    /** Les demandes ouvertes où il manque encore quelqu'un, la date limite la plus proche d'abord. */
    @Transactional(readOnly = true)
    public List<DemandePubliqueResponse> demandesOuvertes() {
        return enrichir(suiviDemandeService.versDto(demandeUrgenteRepository.findByStatutAndDateLimiteAfter(StatutDemande.OUVERTE, LocalDateTime.now(horloge)).stream()
                        .filter(x -> x.getProfilEtablissement().getUtilisateur().peutSeConnecter())
                        .toList()).stream()
                .filter(d -> d.getDonneursManquants() > 0)
                .sorted(Comparator.comparing(DemandeUrgenteResponse::getDateLimite, Comparator.nullsLast(Comparator.naturalOrder())))
                .limit(DEMANDES_AFFICHEES)
                .map(this::versPublic)
                .toList());
    }

    /** Ajoute la photo, le repère et le badge de l'établissement, en deux requêtes pour toute la liste. */
    private List<DemandePubliqueResponse> enrichir(List<DemandePubliqueResponse> demandes) {
        if (demandes.isEmpty()) return demandes;
        Map<Long, LocalDateTime> photos = photoEtablissementService.versions();
        Map<Long, ProfilEtablissement> profils = profilEtablissementRepository.findAllById(
                        demandes.stream().map(DemandePubliqueResponse::getEtablissementId).filter(Objects::nonNull).distinct().toList())
                .stream().collect(Collectors.toMap(ProfilEtablissement::getId, Function.identity()));
        demandes.forEach(d -> {
            ProfilEtablissement p = profils.get(d.getEtablissementId());
            if (p == null) return;
            d.setRepereEtablissement(p.getRepere());
            d.setHorairesEtablissement(p.getHoraires());
            d.setAutorisationVerifiee(p.aAutorisationVerifiee());
            d.setPhotoEtablissement(photos.get(p.getId()));
        });
        return demandes;
    }

    /** L'annuaire public : établissements validés, ceux qui attendent des donneurs d'abord. */
    @Transactional(readOnly = true)
    public List<EtablissementPublicResponse> etablissements() {
        Map<Long, LocalDateTime> photos = photoEtablissementService.versions();
        LocalDateTime maintenant = LocalDateTime.now(horloge);
        Map<Long, List<DemandeUrgente>> ouvertes = demandeUrgenteRepository.findByStatutAndDateLimiteAfter(StatutDemande.OUVERTE, maintenant).stream()
                .collect(Collectors.groupingBy(d -> d.getProfilEtablissement().getId()));
        return profilEtablissementRepository.findByStatutValidation(StatutValidation.VALIDE).stream()
                .filter(p -> p.getUtilisateur().peutSeConnecter())
                .map(p -> {
                    List<DemandeUrgente> demandes = ouvertes.getOrDefault(p.getId(), List.of());
                    return EtablissementPublicResponse.builder()
                            .id(p.getId())
                            .nom(p.getNomEtablissement())
                            .type(p.getTypeEtablissement().name())
                            .ville(p.getVille())
                            .adresse(p.getAdresse())
                            .telephone(p.getTelephone())
                            .repere(p.getRepere())
                            .horaires(p.getHoraires())
                            .photoMiseAJour(photos.get(p.getId()))
                            .autorisationVerifiee(p.aAutorisationVerifiee())
                            .demandesOuvertes(demandes.size())
                            .demandesUrgentes(demandes.stream().filter(d -> d.getNiveauUrgence() == NiveauUrgence.ELEVEE).count())
                            .build();
                })
                .sorted(Comparator.comparing(EtablissementPublicResponse::getDemandesOuvertes).reversed()
                        .thenComparing(EtablissementPublicResponse::getNom, String.CASE_INSENSITIVE_ORDER))
                .toList();
    }

    private DemandePubliqueResponse versPublic(DemandeUrgenteResponse d) {
        return DemandePubliqueResponse.builder()
                .id(d.getId())
                .etablissementId(d.getProfilEtablissementId())
                .code(d.getCodePartage())
                .groupeSanguinRecherche(d.getGroupeSanguinRecherche())
                .groupesCompatibles(d.getGroupesCompatibles())
                .quantiteNecessaire(d.getQuantiteNecessaire())
                .donneursAttendus(d.getDonneursAttendus())
                .pochesRecueillies(d.getPochesRecueillies())
                .donneursManquants(d.getDonneursManquants())
                .niveauUrgence(d.getNiveauUrgence())
                .ouverte(StatutDemande.OUVERTE.name().equals(d.getStatut()))
                .dateCreation(d.getDateCreation())
                .dateLimite(d.getDateLimite())
                .nomEtablissement(d.getNomEtablissement())
                .villeEtablissement(d.getVilleEtablissement())
                .adresseEtablissement(d.getAdresseEtablissement())
                .telephoneEtablissement(d.getTelephoneEtablissement())
                .build();
    }

    @Transactional(readOnly = true)
    public StatistiquesPubliquesResponse statistiques() {
        return StatistiquesPubliquesResponse.builder()
                .donneurs(utilisateurRepository.findByRole(Role.DONNEUR).stream().filter(Utilisateur::peutSeConnecter).count())
                .etablissements(profilEtablissementRepository.findByStatutValidation(StatutValidation.VALIDE).stream()
                        .map(ProfilEtablissement::getUtilisateur).filter(Utilisateur::peutSeConnecter).count())
                .pochesRecueillies(donRepository.countByStatutValidationNot(StatutValidationDon.INVALIDE))
                .demandesOuvertes(demandeUrgenteRepository.countByStatut(StatutDemande.OUVERTE))
                .demandesCompletees(demandeUrgenteRepository.countByMotifCloture(MotifCloture.COMPLETE))
                .villes(profilEtablissementRepository.findByStatutValidation(StatutValidation.VALIDE).stream()
                        .filter(p -> p.getUtilisateur().peutSeConnecter())
                        .map(ProfilEtablissement::getVille).filter(v -> v != null && !v.isBlank())
                        .map(v -> v.trim().toLowerCase(Locale.ROOT)).distinct().count())
                .pochesCeMois(donRepository.countByDateDonBetweenAndStatutValidationNot(
                        LocalDate.now(horloge).withDayOfMonth(1), LocalDate.now(horloge), StatutValidationDon.INVALIDE))
                .venusParPartage(rendezVousDonRepository.countByViaPartageTrue())
                .delaiMedianHeures(delaiMedianHeures())
                .build();
    }

    static final int MINIMUM_POUR_MEDIANE = 3;

    private Long delaiMedianHeures() {
        List<Long> heures = demandeUrgenteRepository.findByMotifCloture(MotifCloture.COMPLETE).stream()
                .filter(d -> d.getDateCloture() != null && d.getDateCreation() != null)
                .map(d -> Duration.between(d.getDateCreation(), d.getDateCloture()).toHours())
                .sorted().toList();
        if (heures.size() < MINIMUM_POUR_MEDIANE) return null;
        int m = heures.size() / 2;
        return heures.size() % 2 == 1 ? heures.get(m) : (heures.get(m - 1) + heures.get(m)) / 2;
    }

    static final int ACTIVITES_AFFICHEES = 8;
    static final int JOURS_ACTIVITE = 30;

    /** Ce qui s'est passé récemment sur le réseau : groupe, ville et heure, jamais un nom. */
    @Transactional(readOnly = true)
    public List<ActivitePubliqueResponse> activite() {
        LocalDateTime depuis = LocalDateTime.now(horloge).minusDays(JOURS_ACTIVITE);
        List<ActivitePubliqueResponse> tout = new ArrayList<>();
        rendezVousDonRepository.findTop8ByDateCreationAfterAndStatutNotOrderByDateCreationDesc(depuis, StatutRendezVous.ANNULE).stream()
                .filter(r -> r.getProfilEtablissement().getUtilisateur().peutSeConnecter())
                .forEach(r -> tout.add(ActivitePubliqueResponse.builder()
                        .type("RESERVATION")
                        .groupeSanguin(r.getProfilDonneur().getGroupeSanguin() == null ? null : r.getProfilDonneur().getGroupeSanguin().getLibelle())
                        .ville(r.getProfilEtablissement().getVille())
                        .date(r.getDateCreation())
                        .build()));
        demandeUrgenteRepository.findTop8ByDateCreationAfterOrderByDateCreationDesc(depuis).stream()
                .filter(d -> d.getProfilEtablissement().getUtilisateur().peutSeConnecter())
                .forEach(d -> tout.add(ActivitePubliqueResponse.builder()
                        .type("DEMANDE_OUVERTE")
                        .groupeSanguin(d.getGroupeSanguinRecherche().getLibelle())
                        .ville(d.getProfilEtablissement().getVille())
                        .code(d.getStatut() == StatutDemande.OUVERTE ? d.getCodePartage() : null)
                        .date(d.getDateCreation())
                        .build()));
        demandeUrgenteRepository.findTop8ByMotifClotureAndDateClotureAfterOrderByDateClotureDesc(MotifCloture.COMPLETE, depuis).stream()
                .filter(d -> d.getProfilEtablissement().getUtilisateur().peutSeConnecter())
                .forEach(d -> tout.add(ActivitePubliqueResponse.builder()
                        .type("DEMANDE_COMPLETE")
                        .groupeSanguin(d.getGroupeSanguinRecherche().getLibelle())
                        .ville(d.getProfilEtablissement().getVille())
                        .date(d.getDateCloture())
                        .build()));
        return tout.stream()
                .filter(a -> a.getDate() != null)
                .sorted(Comparator.comparing(ActivitePubliqueResponse::getDate).reversed())
                .limit(ACTIVITES_AFFICHEES)
                .toList();
    }
}
