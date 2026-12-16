package com.bloodzone.security;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.security.Keys;
import jakarta.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Date;

@Service
public class JwtService {

    @Value("${app.jwt.secret}")
    private String secret;

    @Value("${app.jwt.expiration-ms}")
    private long expirationMs;

    /** Bloque le démarrage si la clé est absente ou trop courte (HS256 exige 32 octets). */
    @PostConstruct
    void verifierCle() {
        if (secret == null || secret.isBlank() || secret.getBytes(StandardCharsets.UTF_8).length < 32) {
            throw new IllegalStateException("JWT_SECRET doit être défini et contenir au moins 32 caractères");
        }
    }

    private SecretKey getKey() {
        return Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
    }

    public String genererToken(UtilisateurPrincipal userDetails) {
        Date maintenant = new Date();
        Date expiration = new Date(maintenant.getTime() + expirationMs);
        return Jwts.builder()
                .subject(userDetails.getUsername())
                .claim("v", userDetails.getUtilisateur().versionDesSessions())
                .issuedAt(maintenant)
                .expiration(expiration)
                .signWith(getKey(), SignatureAlgorithm.HS256)
                .compact();
    }

    public String extraireEmail(String token) {
        return extraireClaims(token).getSubject();
    }

    /** La signature et l'expiration sont contrôlées à la lecture du jeton ; reste à vérifier qu'il n'a pas été révoqué. */
    public boolean estValide(String token, UtilisateurPrincipal utilisateur) {
        Claims claims = extraireClaims(token);
        Integer version = claims.get("v", Integer.class);
        return claims.getSubject().equals(utilisateur.getUsername())
                && version != null && version == utilisateur.getUtilisateur().versionDesSessions();
    }

    private Claims extraireClaims(String token) {
        return Jwts.parser()
                .verifyWith(getKey())
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }
}
