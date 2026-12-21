package com.bloodzone.dto.compte;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MessageContactResponse {
    private Long id;
    private String nom;
    private String email;
    private String sujet;
    private String message;
    private LocalDateTime dateEnvoi;
    private boolean traite;
}
