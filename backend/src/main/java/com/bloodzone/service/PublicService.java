package com.bloodzone.service;

import com.bloodzone.dto.commun.DemandePubliqueResponse;
import com.bloodzone.dto.commun.StatistiquesPubliquesResponse;
import com.bloodzone.dto.donneur.DemandeUrgenteResponse;
import com.bloodzone.entity.ProfilEtablissement;
import com.bloodzone.entity.enums.Role;
import com.bloodzone.entity.enums.StatutDemande;
import com.bloodzone.entity.enums.StatutValidation;
import com.bloodzone.entity.enums.StatutValidationDon;
import com.bloodzone.exception.RessourceNonTrouveeException;
import com.bloodzone.repository.*;
import com.bloodzone.entity.Utilisateur;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Locale;

/** Ce que voit une personne non connectée. Jamais le nom d'un patient ni d'un donneur. */
@Service
@RequiredArgsConstructor
public class PublicService {

    private final DemandeUrgenteRepository demandeUrgenteRepository;
    private final UtilisateurRepository utilisateurRepository;
    private final ProfilEtablissementRepository profilEtablissementRepository;
    private final DonRepository donRepository;
    private final SuiviDemandeService suiviDemandeService;

    @Transactional(readOnly = true)
    public DemandePubliqueResponse demande(String code) {
        DemandeUrgenteResponse d = demandeUrgenteRepository.findByCodePartage(code.toUpperCase(Locale.ROOT))
                .filter(x -> x.getProfilEtablissement().getUtilisateur().peutSeConnecter())
                .map(suiviDemandeService::versDto)
                .orElseThrow(() -> new RessourceNonTrouveeException("Cette demande n'existe pas ou n'est plus disponible"));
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
                .build();
    }
}
