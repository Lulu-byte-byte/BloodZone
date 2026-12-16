package com.bloodzone.security;

import com.bloodzone.entity.enums.Role;
import com.bloodzone.entity.Utilisateur;
import com.bloodzone.service.AuthService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.Authentication;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.security.web.authentication.SimpleUrlAuthenticationSuccessHandler;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.Optional;

/**
 * Après une connexion Google réussie, applique les mêmes règles que la connexion par mot de passe,
 * puis revient au frontend avec un jeton ou l'explication du refus.
 */
@Component
@RequiredArgsConstructor
public class OAuth2SuccessHandler extends SimpleUrlAuthenticationSuccessHandler {

    private final AuthService authService;

    @Value("${app.frontend.url}")
    private String frontendUrl;

    @Override
    public void onAuthenticationSuccess(HttpServletRequest request, HttpServletResponse response,
                                         Authentication authentication) throws IOException {
        OAuth2User profilGoogle = (OAuth2User) authentication.getPrincipal();
        Utilisateur utilisateur = authService.utilisateurGoogle(profilGoogle.getAttribute("email"), profilGoogle.getAttribute("name"));

        Optional<String> refus = utilisateur.getRole() == Role.COORDINATEUR
                ? Optional.of("Le coordinateur se connecte avec son mot de passe et un code")
                : authService.motifRefus(utilisateur);
        // Après « # », la valeur n'est jamais envoyée à un serveur ni écrite dans ses journaux
        String retour = refus.isPresent()
                ? "/connexion?erreur=" + URLEncoder.encode(refus.get(), StandardCharsets.UTF_8)
                : "/connexion-google-succes#token=" + authService.ouvrirSession(utilisateur).getToken();
        getRedirectStrategy().sendRedirect(request, response, frontendUrl + retour);
    }
}
