package com.bloodzone.dto.commun;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/** Un événement récent du réseau, sans aucun nom de personne. */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ActivitePubliqueResponse {
    /** RESERVATION, DEMANDE_OUVERTE ou DEMANDE_COMPLETE */
    private String type;
    private String groupeSanguin;
    private String ville;
    private String code;
    private LocalDateTime date;
}
