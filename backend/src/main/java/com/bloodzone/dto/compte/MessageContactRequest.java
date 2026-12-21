package com.bloodzone.dto.compte;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class MessageContactRequest {
    @NotBlank(message = "Indiquez votre nom")
    @Size(max = 100, message = "Le nom est trop long")
    private String nom;

    @NotBlank(message = "Indiquez votre email")
    @Email(message = "Cet email n'est pas valide")
    @Size(max = 150)
    private String email;

    @NotBlank(message = "Choisissez un sujet")
    @Size(max = 120, message = "Le sujet est trop long")
    private String sujet;

    @NotBlank(message = "Écrivez votre message")
    @Size(min = 10, max = 3000, message = "Le message doit faire entre 10 et 3000 caractères")
    private String message;

    /** Champ caché : un humain le laisse vide, un robot le remplit. */
    private String site;
}
