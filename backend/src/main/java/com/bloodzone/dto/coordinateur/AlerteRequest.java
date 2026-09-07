package com.bloodzone.dto.coordinateur;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class AlerteRequest {
    @NotBlank
    private String groupeSanguin;

    @NotBlank
    private String message;
}
