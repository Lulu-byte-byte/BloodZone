package com.bloodzone.service;

import com.bloodzone.exception.RegleMetierException;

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
import java.util.Iterator;
import java.util.Locale;
import java.util.Set;

/**
 * Une photo reçue est toujours redessinée en JPEG au format demandé : le fichier d'origine,
 * ses métadonnées (position GPS, par exemple) et tout contenu caché ne sont jamais conservés.
 */
final class Images {

    private static final long PIXELS_MAX = 40_000_000;
    private static final Set<String> FORMATS = Set.of("jpeg", "jpg", "png");

    private Images() {
    }

    /** Recadre au centre puis réduit à largeur × hauteur. */
    static byte[] recadrer(byte[] fichier, int largeur, int hauteur) {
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
                return dessiner(lecteur.read(0), largeur, hauteur);
            } finally {
                lecteur.dispose();
            }
        } catch (IOException e) {
            throw new RegleMetierException("Cette photo est illisible");
        }
    }

    private static byte[] dessiner(BufferedImage source, int largeur, int hauteur) throws IOException {
        double ratio = (double) largeur / hauteur;
        int l = source.getWidth();
        int h = source.getHeight();
        if ((double) l / h > ratio) l = (int) Math.round(h * ratio); else h = (int) Math.round(l / ratio);
        int x = (source.getWidth() - l) / 2;
        int y = (source.getHeight() - h) / 2;
        // Une petite photo n'est pas agrandie au-delà de sa taille
        int cibleL = Math.min(largeur, l);
        int cibleH = (int) Math.round(cibleL / ratio);
        BufferedImage cible = new BufferedImage(cibleL, cibleH, BufferedImage.TYPE_INT_RGB);
        Graphics2D g = cible.createGraphics();
        g.setColor(Color.WHITE);
        g.fillRect(0, 0, cibleL, cibleH);
        g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BICUBIC);
        g.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
        g.drawImage(source, 0, 0, cibleL, cibleH, x, y, x + l, y + h, null);
        g.dispose();
        ByteArrayOutputStream sortie = new ByteArrayOutputStream();
        if (!ImageIO.write(cible, "jpg", sortie)) throw new IOException("JPEG indisponible");
        return sortie.toByteArray();
    }
}
