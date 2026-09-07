package com.bloodzone.exception;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ErreurReponse {
    private LocalDateTime horodatage;
    private int statut;
    private String message;
}
