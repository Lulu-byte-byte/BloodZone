package com.bloodzone.service;

import com.bloodzone.dto.donneur.DemandeUrgenteResponse;
import com.bloodzone.dto.donneur.DonResponse;
import com.bloodzone.dto.donneur.RendezVousResponse;
import com.bloodzone.dto.etablissement.*;
import com.bloodzone.entity.*;
import com.bloodzone.entity.enums.*;
import com.bloodzone.exception.RegleMetierException;
import com.bloodzone.exception.RessourceNonTrouveeException;
import com.bloodzone.repository.*;
import com.bloodzone.service.EligibiliteService.Eligibilite;
import lombok.RequiredArgsConstructor;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.security.SecureRandom;
import java.time.Clock;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.time.temporal.TemporalAdjusters;
import java.util.Arrays;
import java.util.EnumSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class EtablissementService {

    /** Sans voyelles ni caractères ambigus : lisible, dictable, sans mot malheureux. */
    private static final String ALPHABET_CODE = "BCDFGHJKLMNPQRSTVWXZ23456789";
    private static final int LONGUEUR_CODE = 10;
    private static final int SEUIL_RUPTURE = 5;
    private static final Set<StatutRendezVous> ATTENDUS = EnumSet.of(
            StatutRendezVous.PLANIFIE, StatutRendezVous.CONFIRME, StatutRendezVous.EFFECTUE);
    private static final DateTimeFormatter JOUR = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    private static final SecureRandom ALEATOIRE = new SecureRandom();

    private final ProfilEtablissementRepository profilEtablissementRepository;
    private final ProfilDonneurRepository profilDonneurRepository;
    private final StockSangRepository stockSangRepository;
    private final DemandeUrgenteRepository demandeUrgenteRepository;
    private final RendezVousDonRepository rendezVousDonRepository;
    private final DonRepository donRepository;
    private final NotificationService notificationService;
    private final SuiviDemandeService suiviDemandeService;
    private final EligibiliteService eligibiliteService;
    private final AutorisationService autorisationService;
    private final ApplicationEventPublisher evenements;
    private final Clock horloge;

    /** Tout l'espace établissement est réservé aux établissements validés, sauf le dossier et la fiche. */
    private ProfilEtablissement profilDe(Utilisateur utilisateur) {
        ProfilEtablissement profil = profilQuelconqueDe(utilisateur);
        if (profil.getStatutValidation() != StatutValidation.VALIDE) {
            throw new RegleMetierException("Votre établissement n'est pas encore validé par un coordinateur");
        }
        return profil;
    }

    public ProfilEtablissement profilQuelconqueDe(Utilisateur utilisateur) {
        return profilEtablissementRepository.findByUtilisateur(utilisateur)
                .orElseThrow(() -> new RessourceNonTrouveeException("Profil établissement introuvable"));
    }

    // ---------------------------------------------------------------- Tableau de bord

    @Transactional(readOnly = true)
    public TableauDeBordEtablissementResponse tableauDeBord(Utilisateur utilisateur) {
        ProfilEtablissement profil = profilDe(utilisateur);
        LocalDate aujourdhui = LocalDate.now(horloge);
        LocalDate lundi = aujourdhui.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY));
        YearMonth mois = YearMonth.from(aujourdhui);

        List<StockSangResponse> stocks = consulterStock(utilisateur);
        List<LocalDate> datesDons = donRepository
                .findByProfilEtablissementAndDateDonGreaterThanEqual(profil, SerieMensuelle.debut(aujourdhui)).stream()
                .map(Don::getDateDon).toList();

        return TableauDeBordEtablissementResponse.builder()
                .stocks(stocks)
                .stockTotal(stocks.stream().mapToLong(StockSangResponse::getQuantitePoches).sum())
                .groupesEnRupture(stocks.stream()
                        .filter(s -> s.getDateMiseAJour() != null && s.getQuantitePoches() < SEUIL_RUPTURE)
                        .map(StockSangResponse::getGroupeSanguin).toList())
                .demandesUrgentesActives(demandeUrgenteRepository.countByProfilEtablissementAndStatut(profil, StatutDemande.OUVERTE))
                .rendezVousAujourdhui(rendezVousEntre(profil, aujourdhui, aujourdhui))
                .rendezVousSemaine(rendezVousEntre(profil, lundi, lundi.plusDays(6)))
                .rendezVousAConfirmer(rendezVousDonRepository.countByProfilEtablissementAndStatutAndDateRendezVousGreaterThanEqual(
                        profil, StatutRendezVous.PLANIFIE, aujourdhui))
                .donsEnAnalyse(donRepository.countByProfilEtablissementAndStatutValidation(profil, StatutValidationDon.EN_ANALYSE))
                .donsCollectesMois(datesDons.stream().filter(d -> YearMonth.from(d).equals(mois)).count())
                .donsCollectesMoisPrecedent(datesDons.stream().filter(d -> YearMonth.from(d).equals(mois.minusMonths(1))).count())
                .tauxPresence(tauxPresence(profil))
                .donsParMois(SerieMensuelle.compter(datesDons, aujourdhui))
                .build();
    }

    private long rendezVousEntre(ProfilEtablissement profil, LocalDate debut, LocalDate fin) {
        return rendezVousDonRepository.countByProfilEtablissementAndStatutInAndDateRendezVousBetween(profil, ATTENDUS, debut, fin);
    }

    private Integer tauxPresence(ProfilEtablissement profil) {
        long venus = rendezVousDonRepository.countByProfilEtablissementAndStatut(profil, StatutRendezVous.EFFECTUE);
        long absents = rendezVousDonRepository.countByProfilEtablissementAndStatut(profil, StatutRendezVous.ABSENT);
        return venus + absents == 0 ? null : (int) Math.round(100.0 * venus / (venus + absents));
    }

    // ---------------------------------------------------------------- Stock

    /** Toujours les 8 groupes, même pour un établissement qui n'a encore rien saisi. */
    public List<StockSangResponse> consulterStock(Utilisateur utilisateur) {
        Map<GroupeSanguin, StockSang> parGroupe = stockSangRepository.findByProfilEtablissement(profilDe(utilisateur)).stream()
                .collect(Collectors.toMap(StockSang::getGroupeSanguin, Function.identity()));
        return Arrays.stream(GroupeSanguin.values()).map(g -> versDto(g, parGroupe.get(g))).toList();
    }

    private StockSangResponse versDto(GroupeSanguin groupe, StockSang stock) {
        return StockSangResponse.builder()
                .id(stock != null ? stock.getId() : null)
                .groupeSanguin(groupe.getLibelle())
                .quantitePoches(stock != null ? stock.getQuantitePoches() : 0)
                .dateMiseAJour(stock != null ? stock.getDateMiseAJour() : null)
                .build();
    }

    @Transactional
    public StockSangResponse mettreAJourStock(Utilisateur utilisateur, String groupeSanguin, StockSangUpdateRequest req) {
        GroupeSanguin groupe = ProfilService.mapGroupeSanguin(groupeSanguin);
        return versDto(groupe, enregistrerStock(profilDe(utilisateur), groupe, ancien -> req.getQuantitePoches()));
    }

    private StockSang enregistrerStock(ProfilEtablissement profil, GroupeSanguin groupe, Function<Integer, Integer> calcul) {
        StockSang stock = stockSangRepository.findByProfilEtablissementAndGroupeSanguin(profil, groupe)
                .orElseGet(() -> StockSang.builder().profilEtablissement(profil).groupeSanguin(groupe).quantitePoches(0).build());
        stock.setQuantitePoches(calcul.apply(stock.getQuantitePoches()));
        stock.setDateMiseAJour(LocalDateTime.now(horloge));
        return stockSangRepository.save(stock);
    }

    // ---------------------------------------------------------------- Demandes urgentes

    @Transactional(readOnly = true)
    public List<DemandeUrgenteResponse> mesDemandesUrgentes(Utilisateur utilisateur) {
        return suiviDemandeService.versDto(
                demandeUrgenteRepository.findByProfilEtablissementOrderByDateCreationDesc(profilDe(utilisateur)));
    }

    @Transactional
    public DemandeUrgenteResponse publierDemandeUrgente(Utilisateur utilisateur, DemandeUrgenteCreateRequest req) {
        ProfilEtablissement profil = profilDe(utilisateur);
        autorisationService.verifierPeutPublier(profil);
        LocalDateTime maintenant = LocalDateTime.now(horloge);
        if (!req.getDateLimite().isAfter(maintenant)) throw new RegleMetierException("La date limite doit être à venir");
        if (req.getDateLimite().isAfter(maintenant.plusDays(60))) {
            throw new RegleMetierException("La date limite ne peut pas dépasser 60 jours");
        }
        NiveauUrgence urgence;
        try {
            urgence = NiveauUrgence.valueOf(req.getNiveauUrgence());
        } catch (IllegalArgumentException e) {
            throw new RegleMetierException("Niveau d'urgence inconnu");
        }

        DemandeUrgente demande = demandeUrgenteRepository.save(DemandeUrgente.builder()
                .profilEtablissement(profil)
                .groupeSanguinRecherche(ProfilService.mapGroupeSanguin(req.getGroupeSanguinRecherche()))
                .quantiteNecessaire(req.getQuantiteNecessaire())
                .niveauUrgence(urgence)
                .description(req.getDescription() == null || req.getDescription().isBlank() ? null : req.getDescription().trim())
                .dateCreation(maintenant)
                .dateLimite(req.getDateLimite())
                .statut(StatutDemande.OUVERTE)
                .codePartage(nouveauCode())
                .build());
        prevenirDonneurs(demande);
        return suiviDemandeService.versDto(demande);
    }

    /** Prévient les donneurs compatibles, éligibles aujourd'hui et de la même ville ; par email aussi si l'urgence est élevée. */
    private void prevenirDonneurs(DemandeUrgente demande) {
        ProfilEtablissement etablissement = demande.getProfilEtablissement();
        String message = etablissement.getNomEtablissement() + " cherche " + demande.getQuantiteNecessaire()
                + " donneur(s) pour un patient " + demande.getGroupeSanguinRecherche().getLibelle()
                + " avant le " + demande.getDateLimite().format(JOUR) + ".";
        List<ProfilDonneur> donneurs = profilDonneurRepository
                .findByGroupeSanguinIn(demande.getGroupeSanguinRecherche().donneursCompatibles()).stream()
                .filter(d -> d.getUtilisateur().peutSeConnecter())
                .filter(d -> Villes.memeVille(d.getVille(), etablissement.getVille()))
                .filter(d -> eligibiliteService.aujourdhui(d).eligible())
                .toList();
        donneurs.forEach(d -> notificationService.creer(d.getUtilisateur(), message,
                TypeNotification.DEMANDE_URGENTE, "/d/" + demande.getCodePartage() + "?app=1"));

        if (demande.getNiveauUrgence() == NiveauUrgence.ELEVEE) {
            List<AlerteDemande.Destinataire> emails = donneurs.stream().filter(ProfilDonneur::accepteAlertesEmail)
                    .map(d -> new AlerteDemande.Destinataire(d.getUtilisateur().getEmail(), d.getUtilisateur().getNom())).toList();
            if (!emails.isEmpty()) evenements.publishEvent(new AlerteDemande(message, "/d/" + demande.getCodePartage() + "?app=1", emails));
        }
    }

    private String nouveauCode() {
        StringBuilder code = new StringBuilder(LONGUEUR_CODE);
        for (int i = 0; i < LONGUEUR_CODE; i++) code.append(ALPHABET_CODE.charAt(ALEATOIRE.nextInt(ALPHABET_CODE.length())));
        return code.toString();
    }

    @Transactional
    public void cloturerDemandeUrgente(Utilisateur utilisateur, Long demandeId) {
        ProfilEtablissement profil = profilDe(utilisateur);
        DemandeUrgente demande = demandeUrgenteRepository.findVerrouilleeById(demandeId)
                .orElseThrow(() -> new RessourceNonTrouveeException("Demande introuvable"));
        if (!demande.getProfilEtablissement().getId().equals(profil.getId())) {
            throw new RegleMetierException("Cette demande n'appartient pas à votre établissement");
        }
        if (demande.getStatut() == StatutDemande.CLOTUREE) throw new RegleMetierException("Cette demande est déjà close");
        suiviDemandeService.cloturer(demande, MotifCloture.ETABLISSEMENT);

        rendezVousDonRepository.findByDemandeUrgenteIn(List.of(demande)).stream()
                .filter(r -> SuiviDemandeService.A_VENIR.contains(r.getStatut()))
                .forEach(r -> notificationService.creer(r.getProfilDonneur().getUtilisateur(),
                        "La demande à laquelle vous répondiez est close. Votre rendez-vous du "
                                + r.getDateRendezVous().format(JOUR) + " reste utile : votre don ira à la réserve de "
                                + profil.getNomEtablissement() + ".",
                        TypeNotification.RENDEZ_VOUS, "/donneur/rendez-vous"));
    }

    // ---------------------------------------------------------------- Rendez-vous

    public List<RendezVousResponse> listerRendezVous(Utilisateur utilisateur) {
        return rendezVousDonRepository.findByProfilEtablissementOrderByDateRendezVousDesc(profilDe(utilisateur)).stream()
                .map(RendezVousMapper::versDto).toList();
    }

    @Transactional
    public RendezVousResponse changerStatutRendezVous(Utilisateur utilisateur, Long rendezVousId, RendezVousConfirmerRequest req) {
        RendezVousDon rdv = rendezVousDe(profilDe(utilisateur), rendezVousId);
        StatutRendezVous nouveau;
        try {
            nouveau = StatutRendezVous.valueOf(req.getStatut());
        } catch (IllegalArgumentException e) {
            throw new RegleMetierException("Statut inconnu");
        }
        StatutRendezVous actuel = rdv.getStatut();
        boolean passeOuAujourdhui = !rdv.getDateRendezVous().isAfter(LocalDate.now(horloge));
        boolean autorise = switch (nouveau) {
            case CONFIRME -> actuel == StatutRendezVous.PLANIFIE;
            case ANNULE -> SuiviDemandeService.A_VENIR.contains(actuel);
            case ABSENT -> SuiviDemandeService.A_VENIR.contains(actuel) && passeOuAujourdhui;
            // « Effectué » vient uniquement de l'enregistrement du don
            case PLANIFIE, EFFECTUE -> false;
        };
        if (!autorise) throw new RegleMetierException("Ce changement n'est pas possible pour ce rendez-vous");

        rdv.setStatut(nouveau);
        rendezVousDonRepository.save(rdv);
        String quand = rdv.getDateRendezVous().format(JOUR) + " à " + rdv.getCreneauHoraire();
        String etablissement = rdv.getProfilEtablissement().getNomEtablissement();
        if (nouveau == StatutRendezVous.CONFIRME) {
            notificationService.creer(rdv.getProfilDonneur().getUtilisateur(),
                    etablissement + " vous attend le " + quand + ". Pensez à manger et à bien boire avant de venir.",
                    TypeNotification.RENDEZ_VOUS, "/donneur/rendez-vous");
        } else if (nouveau == StatutRendezVous.ANNULE) {
            notificationService.creer(rdv.getProfilDonneur().getUtilisateur(),
                    etablissement + " a dû annuler votre rendez-vous du " + quand + ". Vous pouvez en choisir un autre.",
                    TypeNotification.RENDEZ_VOUS, "/donneur/rendez-vous");
        }
        return RendezVousMapper.versDto(rdv);
    }

    private RendezVousDon rendezVousDe(ProfilEtablissement profil, Long id) {
        RendezVousDon rdv = rendezVousDonRepository.findById(id)
                .orElseThrow(() -> new RessourceNonTrouveeException("Rendez-vous introuvable"));
        if (!rdv.getProfilEtablissement().getId().equals(profil.getId())) {
            throw new RegleMetierException("Ce rendez-vous n'appartient pas à votre établissement");
        }
        return rdv;
    }

    // ---------------------------------------------------------------- Dons et analyses

    @Transactional
    public DonResponse enregistrerDon(Utilisateur utilisateur, DonCreateRequest req) {
        ProfilEtablissement profil = profilDe(utilisateur);
        RendezVousDon rdv = rendezVousDe(profil, req.getRendezVousId());
        LocalDate aujourdhui = LocalDate.now(horloge);

        if (rdv.getStatut() == StatutRendezVous.EFFECTUE || rdv.getDon() != null) {
            throw new RegleMetierException("Le don de ce rendez-vous est déjà enregistré");
        }
        if (rdv.getStatut() != StatutRendezVous.CONFIRME) throw new RegleMetierException("Confirmez d'abord ce rendez-vous");
        if (rdv.getDateRendezVous().isAfter(aujourdhui)) {
            throw new RegleMetierException("Ce rendez-vous est prévu le " + rdv.getDateRendezVous().format(JOUR));
        }
        ProfilDonneur donneur = rdv.getProfilDonneur();
        Eligibilite eligibilite = eligibiliteService.aujourdhui(donneur);
        if (!eligibilite.eligible()) throw new RegleMetierException("Don impossible. " + eligibilite.motif());

        GroupeSanguin groupe = groupeDuDon(donneur, req.getGroupeTeste());
        donneur.setGroupeSanguin(groupe);
        donneur.setGroupeVerifie(true);
        donneur.setDateDernierDon(aujourdhui);
        profilDonneurRepository.save(donneur);

        DemandeUrgente demande = rdv.getDemandeUrgente() == null ? null
                : demandeUrgenteRepository.findVerrouilleeById(rdv.getDemandeUrgente().getId()).orElse(null);
        if (demande != null && !groupe.peutDonnerA(demande.getGroupeSanguinRecherche())) {
            // Le test révèle un groupe incompatible : le don va à la réserve et la place se libère
            rdv.setDemandeUrgente(null);
            demande = null;
        }
        Don don = donRepository.save(Don.builder()
                .rendezVous(rdv)
                .profilDonneur(donneur)
                .profilEtablissement(profil)
                .dateDon(aujourdhui)
                .quantiteMl(req.getQuantiteMl())
                .groupeSanguin(groupe)
                .statutValidation(StatutValidationDon.EN_ANALYSE)
                .build());
        rdv.setDon(don);
        rdv.setStatut(StatutRendezVous.EFFECTUE);
        rendezVousDonRepository.save(rdv);
        suiviDemandeService.actualiser(demande);

        notificationService.creer(donneur.getUtilisateur(),
                "Merci pour votre don à " + profil.getNomEtablissement() + ". Votre poche est en cours d'analyse.",
                TypeNotification.RESULTAT_DON, "/donneur/historique");
        return RendezVousMapper.versDto(don);
    }

    private GroupeSanguin groupeDuDon(ProfilDonneur donneur, String groupeTeste) {
        if (groupeTeste == null || groupeTeste.isBlank()) {
            // Ne jamais se fier à un groupe seulement déclaré : une poche mal étiquetée met un patient en danger
            if (!donneur.aGroupeVerifie()) throw new RegleMetierException("Indiquez le groupe sanguin testé sur place");
            return donneur.getGroupeSanguin();
        }
        GroupeSanguin teste = ProfilService.mapGroupeSanguin(groupeTeste);
        if (donneur.aGroupeVerifie() && teste != donneur.getGroupeSanguin()) {
            throw new RegleMetierException("Le groupe testé (" + teste.getLibelle() + ") diffère du groupe déjà vérifié ("
                    + donneur.getGroupeSanguin().getLibelle() + "). Refaites le test avant de continuer.");
        }
        return teste;
    }

    public List<DonResponse> dons(Utilisateur utilisateur) {
        return donRepository.findByProfilEtablissementOrderByDateDonDesc(profilDe(utilisateur)).stream()
                .map(RendezVousMapper::versDto).toList();
    }

    /** La poche n'entre dans le stock qu'une fois les analyses conformes. */
    @Transactional
    public DonResponse enregistrerAnalyse(Utilisateur utilisateur, Long donId, boolean conforme) {
        ProfilEtablissement profil = profilDe(utilisateur);
        Don don = donRepository.findById(donId).orElseThrow(() -> new RessourceNonTrouveeException("Don introuvable"));
        if (!don.getProfilEtablissement().getId().equals(profil.getId())) {
            throw new RegleMetierException("Ce don n'appartient pas à votre établissement");
        }
        if (don.getStatutValidation() != StatutValidationDon.EN_ANALYSE) {
            throw new RegleMetierException("Le résultat de ce don est déjà enregistré");
        }
        don.setStatutValidation(conforme ? StatutValidationDon.VALIDE : StatutValidationDon.INVALIDE);
        don.setDateAnalyse(LocalDate.now(horloge));
        donRepository.save(don);
        if (conforme) {
            enregistrerStock(profil, don.getGroupeSanguin(), ancien -> ancien + 1);
        }
        if (don.getRendezVous() != null && don.getRendezVous().getDemandeUrgente() != null) {
            demandeUrgenteRepository.findVerrouilleeById(don.getRendezVous().getDemandeUrgente().getId())
                    .ifPresent(suiviDemandeService::actualiser);
        }
        // Aucun résultat médical dans l'application : il se donne en face à face
        notificationService.creer(don.getProfilDonneur().getUtilisateur(), conforme
                        ? "Votre don du " + don.getDateDon().format(JOUR) + " est validé : la poche est disponible pour un patient."
                        : "Votre don du " + don.getDateDon().format(JOUR) + " a été traité. " + profil.getNomEtablissement()
                                + " souhaite vous parler : passez ou appelez quand vous pouvez.",
                TypeNotification.RESULTAT_DON, "/donneur/historique");
        return RendezVousMapper.versDto(don);
    }
}
