package com.bloodzone.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

/** Photo du donneur ou logo de l'établissement, déjà redimensionné. En base, car le disque de Render est effacé à chaque déploiement. */
@Entity
@Table(name = "photos_profil")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PhotoProfil {

    @Id
    @Column(name = "utilisateur_id")
    private Long utilisateurId;

    @Column(name = "image", nullable = false, length = 500_000)
    private byte[] image;

    @Column(name = "date_mise_a_jour", nullable = false)
    private LocalDateTime dateMiseAJour;
}
