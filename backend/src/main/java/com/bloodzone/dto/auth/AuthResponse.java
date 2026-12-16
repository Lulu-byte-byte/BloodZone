package com.bloodzone.dto.auth;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AuthResponse {
    /** Vrai quand un code vient d'être envoyé par email : aucun jeton n'est encore délivré. */
    private boolean codeRequis;
    private String token;
    private String nom;
    private String email;
    private String role;
}
