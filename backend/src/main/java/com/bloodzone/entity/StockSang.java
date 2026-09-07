package com.bloodzone.entity;

import com.bloodzone.entity.enums.GroupeSanguin;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Entity
@Table(name = "stocks_sang", uniqueConstraints = @UniqueConstraint(columnNames = {"profil_etablissement_id", "groupe_sanguin"}))
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class StockSang {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "profil_etablissement_id", nullable = false)
    private ProfilEtablissement profilEtablissement;

    @Enumerated(EnumType.STRING)
    @Column(name = "groupe_sanguin", nullable = false)
    private GroupeSanguin groupeSanguin;

    @Column(name = "quantite_poches", nullable = false)
    @Builder.Default
    private Integer quantitePoches = 0;

    @Column(name = "date_mise_a_jour")
    private LocalDateTime dateMiseAJour;
}
