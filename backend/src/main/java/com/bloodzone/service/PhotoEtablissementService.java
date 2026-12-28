package com.bloodzone.service;

import com.bloodzone.dto.autorisation.PhotoAVerifierResponse;
import com.bloodzone.entity.PhotoEtablissement;
import com.bloodzone.entity.ProfilEtablissement;
import com.bloodzone.entity.Utilisateur;
import com.bloodzone.entity.enums.ActionSecurite;
import com.bloodzone.entity.enums.Role;
import com.bloodzone.entity.enums.StatutValidation;
import com.bloodzone.entity.enums.TypeNotification;
import com.bloodzone.exception.RegleMetierException;
import com.bloodzone.exception.RessourceNonTrouveeException;
import com.bloodzone.repository.PhotoEtablissementRepository;
import com.bloodzone.repository.ProfilEtablissementRepository;
import com.bloodzone.repository.UtilisateurRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * La vraie photo de l'établissement, pour que le donneur reconnaisse l'entrée.
 * Chaque nouvelle photo attend l'accord d'un coordinateur avant d'être montrée.
 */
@Service
@RequiredArgsConstructor
public class PhotoEtablissementService {

    private static final int LARGEUR = 1280;
    private static final int HAUTEUR = 960;
    private static final int OCTETS_MAX = 5 * 1024 * 1024;

    private final PhotoEtablissementRepository photoEtablissementRepository;
    private final ProfilEtablissementRepository profilEtablissementRepository;
    private final UtilisateurRepository utilisateurRepository;
    private final NotificationService notificationService;
    private final JournalService journal;
    private final Clock horloge;

    @Transactional
    public LocalDateTime enregistrer(ProfilEtablissement profil, byte[] fichier) {
        if (fichier == null || fichier.length == 0) throw new RegleMetierException("Choisissez une photo");
        if (fichier.length > OCTETS_MAX) throw new RegleMetierException("La photo ne doit pas dépasser 5 Mo");
        LocalDateTime maintenant = LocalDateTime.now(horloge);
        photoEtablissementRepository.save(PhotoEtablissement.builder()
                .etablissementId(profil.getId())
                .image(Images.recadrer(fichier, LARGEUR, HAUTEUR))
                .dateMiseAJour(maintenant)
                .validee(false)
                .build());
        utilisateurRepository.findByRole(Role.COORDINATEUR).forEach(c -> notificationService.creer(c,
                profil.getNomEtablissement() + " a envoyé une nouvelle photo à vérifier.",
                TypeNotification.INFO, "/coordinateur/verifications"));
        return maintenant;
    }

    @Transactional
    public void supprimer(ProfilEtablissement profil) {
        photoEtablissementRepository.findById(profil.getId()).ifPresent(photoEtablissementRepository::delete);
    }

    public Optional<PhotoEtablissement> photoDe(ProfilEtablissement profil) {
        return photoEtablissementRepository.findById(profil.getId());
    }

    /** L'établissement voit sa propre photo, même en attente. */
    public byte[] lirePropre(ProfilEtablissement profil) {
        return photoDe(profil).map(PhotoEtablissement::getImage).orElseThrow(() -> new RessourceNonTrouveeException("Aucune photo"));
    }

    /** Toutes les versions approuvées en une requête, sans charger les images. */
    public Map<Long, LocalDateTime> versions() {
        return photoEtablissementRepository.versions().stream()
                .collect(Collectors.toMap(PhotoEtablissementRepository.Version::getEtablissementId,
                        PhotoEtablissementRepository.Version::getDateMiseAJour));
    }

    /** Seuls les établissements validés et actifs montrent leur photo approuvée au public. */
    @Transactional(readOnly = true)
    public byte[] lirePublique(Long etablissementId) {
        ProfilEtablissement profil = profilEtablissementRepository.findById(etablissementId)
                .filter(p -> p.getStatutValidation() == StatutValidation.VALIDE && p.getUtilisateur().peutSeConnecter())
                .orElseThrow(() -> new RessourceNonTrouveeException("Aucune photo"));
        return photoDe(profil).filter(PhotoEtablissement::estValidee).map(PhotoEtablissement::getImage)
                .orElseThrow(() -> new RessourceNonTrouveeException("Aucune photo"));
    }

    // ---------------------------------------------------------------- Coordinateur

    @Transactional(readOnly = true)
    public List<PhotoAVerifierResponse> aVerifier() {
        List<PhotoEtablissementRepository.Version> enAttente = photoEtablissementRepository.aVerifier();
        Map<Long, ProfilEtablissement> profils = profilEtablissementRepository.findAllById(
                        enAttente.stream().map(PhotoEtablissementRepository.Version::getEtablissementId).toList())
                .stream().collect(Collectors.toMap(ProfilEtablissement::getId, p -> p));
        return enAttente.stream()
                .map(v -> {
                    ProfilEtablissement p = profils.get(v.getEtablissementId());
                    return p == null || p.getStatutValidation() == StatutValidation.REJETE ? null
                            : new PhotoAVerifierResponse(p.getUtilisateur().getId(), p.getNomEtablissement(), p.getVille(), v.getDateMiseAJour());
                })
                .filter(Objects::nonNull)
                .toList();
    }

    @Transactional(readOnly = true)
    public byte[] lirePourCoordinateur(Long utilisateurId) {
        return lirePropre(etablissementDe(utilisateurId));
    }

    @Transactional
    public void approuver(Utilisateur coordinateur, Long utilisateurId) {
        ProfilEtablissement profil = etablissementDe(utilisateurId);
        PhotoEtablissement photo = photoDe(profil).orElseThrow(() -> new RessourceNonTrouveeException("Aucune photo"));
        photo.setValidee(true);
        photoEtablissementRepository.save(photo);
        journal.noter(ActionSecurite.PHOTO_ETABLISSEMENT_APPROUVEE, coordinateur.getEmail(), profil.getNomEtablissement());
        notificationService.creer(profil.getUtilisateur(), "Votre photo est approuvée : les donneurs la voient maintenant.",
                TypeNotification.INFO, "/etablissement/fiche");
    }

    @Transactional
    public void retirerParCoordinateur(Utilisateur coordinateur, Long utilisateurId) {
        ProfilEtablissement profil = etablissementDe(utilisateurId);
        if (photoDe(profil).isEmpty()) return;
        photoEtablissementRepository.deleteById(profil.getId());
        journal.noter(ActionSecurite.PHOTO_ETABLISSEMENT_RETIREE, coordinateur.getEmail(), profil.getNomEtablissement());
        notificationService.creer(profil.getUtilisateur(),
                "Votre photo n'a pas été retenue. Montrez l'entrée ou la façade, en plein jour, sans personne reconnaissable.",
                TypeNotification.INFO, "/etablissement/fiche");
    }

    private ProfilEtablissement etablissementDe(Long utilisateurId) {
        return profilEtablissementRepository.findByUtilisateurId(utilisateurId)
                .orElseThrow(() -> new RessourceNonTrouveeException("Établissement introuvable"));
    }
}
