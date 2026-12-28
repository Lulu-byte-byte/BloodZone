package com.bloodzone.dto.auth;

import com.bloodzone.entity.enums.Role;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import com.bloodzone.dto.autorisation.DossierAutorisationRequest;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class InscriptionRequest {

    @NotBlank(message = "Le nom est obligatoire")
    private String nom;

    @NotBlank(message = "L'email est obligatoire")
    @Email(message = "Format d'email invalide")
    private String email;

    @NotBlank(message = "Le mot de passe est obligatoire")
    @Size(min = 8, max = 72, message = "Le mot de passe doit contenir entre 8 et 72 caractères")
    private String motDePasse;

    @NotNull(message = "Le rôle est obligatoire")
    private Role role;

    // Champs optionnels selon le rôle
    private String nomEtablissement;
    private String typeEtablissement;
    private String ville;
    private String adresse;
    private String telephone;

    /** Établissement : ce qui accompagne la copie de l'acte d'autorisation. */
    private DossierAutorisationRequest autorisation;
}
