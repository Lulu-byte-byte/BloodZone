package com.bloodzone.dto.autorisation;

import java.time.LocalDateTime;

/** Une photo d'établissement en attente d'un coordinateur. */
public record PhotoAVerifierResponse(Long utilisateurId, String nomEtablissement, String ville, LocalDateTime dateEnvoi) {
}
