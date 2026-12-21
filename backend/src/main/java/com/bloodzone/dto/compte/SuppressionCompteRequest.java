package com.bloodzone.dto.compte;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class SuppressionCompteRequest {
    /** Obligatoire pour un compte créé avec email et mot de passe. */
    private String motDePasse;
    /** Le mot SUPPRIMER, tapé par la personne. */
    private String confirmation;
}
