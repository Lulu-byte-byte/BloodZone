package com.bloodzone.service;

import java.util.List;

/** Publié avec une demande très urgente ; traité après l'enregistrement, hors de la requête de l'établissement. */
public record AlerteDemande(String message, String lien, List<Destinataire> destinataires) {
    public record Destinataire(String email, String nom) {
    }
}
