package com.bloodzone.dto.autorisation;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.time.LocalDateTime;

/** Le dossier tel que le voit le coordinateur, ou l'établissement lui-même. */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DossierAutorisationResponse {
    /** Identifiant de l'utilisateur, comme dans la liste des comptes. */
    private Long utilisateurId;
    private String nomEtablissement;
    private String typeEtablissement;
    private String ville;
    private String adresse;
    private String telephone;
    private String responsable;
    private String email;
    private LocalDateTime dateInscription;
    private String statutValidation;

    private String statutJuridique;
    private String numeroAutorisation;
    private LocalDate dateAutorisation;
    private String categorieAutorisation;
    private LocalDateTime dateDeclaration;

    private boolean pieceDeposee;
    private String typePiece;
    private Long taillePiece;
    private LocalDateTime dateDepot;

    private boolean autorisationVerifiee;
    private LocalDateTime dateVerification;
    private boolean pieceDemandee;
    private String messageCoordinateur;
    private LocalDateTime dateLimite;
}
