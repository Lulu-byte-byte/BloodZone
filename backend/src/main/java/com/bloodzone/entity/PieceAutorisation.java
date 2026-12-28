package com.bloodzone.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

/**
 * Copie de l'acte qui autorise l'établissement à exercer. Jamais publiée :
 * seul un coordinateur peut l'ouvrir, et chaque ouverture est journalisée.
 */
@Entity
@Table(name = "pieces_autorisation")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PieceAutorisation {

    @Id
    @Column(name = "etablissement_id")
    private Long etablissementId;

    @Column(name = "contenu", nullable = false, length = 11_000_000)
    private byte[] contenu;

    /** application/pdf, image/jpeg ou image/png, déduit du contenu et non du nom du fichier. */
    @Column(name = "type_contenu", nullable = false, length = 40)
    private String typeContenu;

    @Column(name = "taille_octets", nullable = false)
    private long tailleOctets;

    @Column(name = "date_depot", nullable = false)
    private LocalDateTime dateDepot;
}
