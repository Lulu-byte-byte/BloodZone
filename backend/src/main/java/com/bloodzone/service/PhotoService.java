package com.bloodzone.service;

import com.bloodzone.entity.PhotoProfil;
import com.bloodzone.entity.Utilisateur;
import com.bloodzone.exception.RegleMetierException;
import com.bloodzone.exception.RessourceNonTrouveeException;
import com.bloodzone.repository.PhotoProfilRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.imageio.ImageIO;
import javax.imageio.ImageReader;
import javax.imageio.stream.ImageInputStream;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.time.Clock;
import java.time.LocalDateTime;
import java.util.Iterator;
import java.util.Locale;
import java.util.Optional;
import java.util.Set;

/**
 * L'image est toujours redessinée en JPEG carré : le fichier d'origine, ses métadonnées
 * (position GPS, par exemple) et tout contenu caché ne sont jamais conservés.
 */
@Service
@RequiredArgsConstructor
public class PhotoService {

    private static final int COTE = 320;
    private static final long PIXELS_MAX = 40_000_000;
    private static final int OCTETS_MAX = 5 * 1024 * 1024;
    private static final Set<String> FORMATS = Set.of("jpeg", "jpg", "png");

    private final PhotoProfilRepository photoProfilRepository;
    private final Clock horloge;

    @Transactional
    public LocalDateTime enregistrer(Utilisateur utilisateur, byte[] fichier) {
        if (fichier == null || fichier.length == 0) throw new RegleMetierException("Choisissez une photo");
        if (fichier.length > OCTETS_MAX) throw new RegleMetierException("La photo ne doit pas dépasser 5 Mo");
        LocalDateTime maintenant = LocalDateTime.now(horloge);
        photoProfilRepository.save(PhotoProfil.builder()
                .utilisateurId(utilisateur.getId())
                .image(redessiner(fichier))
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

    private byte[] redessiner(byte[] fichier) {
        try (ImageInputStream flux = ImageIO.createImageInputStream(new ByteArrayInputStream(fichier))) {
            Iterator<ImageReader> lecteurs = ImageIO.getImageReaders(flux);
            if (!lecteurs.hasNext()) throw new RegleMetierException("Format non reconnu : utilisez une photo JPEG ou PNG");
            ImageReader lecteur = lecteurs.next();
            try {
                if (!FORMATS.contains(lecteur.getFormatName().toLowerCase(Locale.ROOT))) {
                    throw new RegleMetierException("Format non reconnu : utilisez une photo JPEG ou PNG");
                }
                lecteur.setInput(flux, true, true);
                // Dimensions lues avant de décoder, pour refuser une image piégée
                if ((long) lecteur.getWidth(0) * lecteur.getHeight(0) > PIXELS_MAX) {
                    throw new RegleMetierException("Cette photo est trop grande");
                }
                return carre(lecteur.read(0));
            } finally {
                lecteur.dispose();
            }
        } catch (IOException e) {
            throw new RegleMetierException("Cette photo est illisible");
        }
    }

    private byte[] carre(BufferedImage source) throws IOException {
        int cote = Math.min(source.getWidth(), source.getHeight());
        int x = (source.getWidth() - cote) / 2;
        int y = (source.getHeight() - cote) / 2;
        BufferedImage cible = new BufferedImage(COTE, COTE, BufferedImage.TYPE_INT_RGB);
        Graphics2D g = cible.createGraphics();
        g.setColor(Color.WHITE);
        g.fillRect(0, 0, COTE, COTE);
        g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BICUBIC);
        g.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
        g.drawImage(source, 0, 0, COTE, COTE, x, y, x + cote, y + cote, null);
        g.dispose();
        ByteArrayOutputStream sortie = new ByteArrayOutputStream();
        if (!ImageIO.write(cible, "jpg", sortie)) throw new IOException("JPEG indisponible");
        return sortie.toByteArray();
    }
}
