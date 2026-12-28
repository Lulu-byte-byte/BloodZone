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

    /** bytea : jusqu'à 10 Mo, sur PostgreSQL comme sur H2 (mode PostgreSQL) pour les tests. */
    @Column(name = "contenu", nullable = false, columnDefinition = "bytea")
    private byte[] contenu;

    /** application/pdf, image/jpeg ou image/png, déduit du contenu et non du nom du fichier. */
    @Column(name = "type_contenu", nullable = false, length = 40)
    private String typeContenu;

    @Column(name = "taille_octets", nullable = false)
    private long tailleOctets;

    @Column(name = "date_depot", nullable = false)
    private LocalDateTime dateDepot;
}
