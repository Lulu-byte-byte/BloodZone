package com.bloodzone.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

/** Photo de la façade ou de l'entrée, redessinée en JPEG 4:3. Montrée aux donneurs une fois approuvée par un coordinateur. */
@Entity
@Table(name = "photos_etablissement")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PhotoEtablissement {

    @Id
    @Column(name = "etablissement_id")
    private Long etablissementId;

    @Column(name = "image", nullable = false, length = 1_000_000)
    private byte[] image;

    @Column(name = "date_mise_a_jour", nullable = false)
    private LocalDateTime dateMiseAJour;

    @Column(name = "validee")
    private Boolean validee;

    public boolean estValidee() {
        return Boolean.TRUE.equals(validee);
    }
}
