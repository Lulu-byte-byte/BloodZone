package com.bloodzone.service;

import com.bloodzone.entity.PhotoProfil;
import com.bloodzone.entity.Utilisateur;
import com.bloodzone.exception.RegleMetierException;
import com.bloodzone.exception.RessourceNonTrouveeException;
import com.bloodzone.repository.PhotoProfilRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.LocalDateTime;
import java.util.Optional;

/** Photo du donneur ou logo de l'établissement, redessinée en JPEG carré (voir {@link Images}). */
@Service
@RequiredArgsConstructor
public class PhotoService {

    private static final int COTE = 320;
    private static final int OCTETS_MAX = 5 * 1024 * 1024;

    private final PhotoProfilRepository photoProfilRepository;
    private final Clock horloge;

    @Transactional
    public LocalDateTime enregistrer(Utilisateur utilisateur, byte[] fichier) {
        if (fichier == null || fichier.length == 0) throw new RegleMetierException("Choisissez une photo");
        if (fichier.length > OCTETS_MAX) throw new RegleMetierException("La photo ne doit pas dépasser 5 Mo");
        LocalDateTime maintenant = LocalDateTime.now(horloge);
        photoProfilRepository.save(PhotoProfil.builder()
                .utilisateurId(utilisateur.getId())
                .image(Images.recadrer(fichier, COTE, COTE))
                .dateMiseAJour(maintenant)
                .build());
        return maintenant;
    }

    public byte[] lire(Utilisateur utilisateur) {
        return photoProfilRepository.findById(utilisateur.getId()).map(PhotoProfil::getImage)
                .orElseThrow(() -> new RessourceNonTrouveeException("Aucune photo"));
    }

    public Optional<LocalDateTime> dateMiseAJour(Utilisateur utilisateur) {
        return photoProfilRepository.findById(utilisateur.getId()).map(PhotoProfil::getDateMiseAJour);
    }

    @Transactional
    public void supprimer(Utilisateur utilisateur) {
        photoProfilRepository.findById(utilisateur.getId()).ifPresent(photoProfilRepository::delete);
    }
}
