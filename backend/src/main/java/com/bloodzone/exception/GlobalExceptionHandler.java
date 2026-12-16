package com.bloodzone.exception;

import lombok.extern.slf4j.Slf4j;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.multipart.MaxUploadSizeExceededException;
import org.springframework.web.servlet.resource.NoResourceFoundException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

@RestControllerAdvice
@Slf4j
public class GlobalExceptionHandler {

    @ExceptionHandler(RegleMetierException.class)
    public ResponseEntity<ErreurReponse> gererRegleMetier(RegleMetierException ex) {
        return construire(HttpStatus.BAD_REQUEST, ex.getMessage());
    }

    @ExceptionHandler(TropDeTentativesException.class)
    public ResponseEntity<ErreurReponse> gererTropDeTentatives(TropDeTentativesException ex) {
        return construire(HttpStatus.TOO_MANY_REQUESTS, ex.getMessage());
    }

    @ExceptionHandler(RessourceNonTrouveeException.class)
    public ResponseEntity<ErreurReponse> gererRessourceNonTrouvee(RessourceNonTrouveeException ex) {
        return construire(HttpStatus.NOT_FOUND, ex.getMessage());
    }

    @ExceptionHandler({BadCredentialsException.class, UsernameNotFoundException.class})
    public ResponseEntity<ErreurReponse> gererAuthentification(RuntimeException ex) {
        return construire(HttpStatus.UNAUTHORIZED, "Email ou mot de passe incorrect");
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<Map<String, String>> gererValidation(MethodArgumentNotValidException ex) {
        Map<String, String> erreurs = new HashMap<>();
        // « message » : le premier problème, affiché tel quel par le frontend
        ex.getBindingResult().getFieldErrors().stream().findFirst()
                .ifPresent(e -> erreurs.put("message", e.getDefaultMessage()));
        for (FieldError erreur : ex.getBindingResult().getFieldErrors()) {
            erreurs.put(erreur.getField(), erreur.getDefaultMessage());
        }
        return ResponseEntity.badRequest().body(erreurs);
    }

    @ExceptionHandler({HttpMessageNotReadableException.class, MethodArgumentTypeMismatchException.class,
            MissingServletRequestParameterException.class})
    public ResponseEntity<ErreurReponse> gererRequeteIllisible(Exception ex) {
        return construire(HttpStatus.BAD_REQUEST, "Certaines informations sont manquantes ou mal formées");
    }

    @ExceptionHandler(MaxUploadSizeExceededException.class)
    public ResponseEntity<ErreurReponse> gererFichierTropLourd(MaxUploadSizeExceededException ex) {
        return construire(HttpStatus.PAYLOAD_TOO_LARGE, "La photo ne doit pas dépasser 5 Mo");
    }

    @ExceptionHandler(NoResourceFoundException.class)
    public ResponseEntity<ErreurReponse> gererAdresseInconnue(NoResourceFoundException ex) {
        return construire(HttpStatus.NOT_FOUND, "Page introuvable");
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErreurReponse> gererGenerique(Exception ex) {
        log.error("Erreur inattendue", ex);
        return construire(HttpStatus.INTERNAL_SERVER_ERROR, "Une erreur inattendue est survenue");
    }

    private ResponseEntity<ErreurReponse> construire(HttpStatus statut, String message) {
        return ResponseEntity.status(statut).body(ErreurReponse.builder()
                .horodatage(LocalDateTime.now())
                .statut(statut.value())
                .message(message)
                .build());
    }
}
