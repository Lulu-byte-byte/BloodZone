package com.bloodzone.security;

import com.bloodzone.entity.ProfilDonneur;
import com.bloodzone.entity.Utilisateur;
import com.bloodzone.entity.enums.MethodeConnexion;
import com.bloodzone.entity.enums.Role;
import com.bloodzone.repository.ProfilDonneurRepository;
import com.bloodzone.repository.UtilisateurRepository;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.Authentication;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.security.web.authentication.SimpleUrlAuthenticationSuccessHandler;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.time.LocalDateTime;

/**
 * Gère la redirection après une connexion Google réussie : crée le compte
 * donneur s'il n'existe pas encore, puis redirige vers le frontend avec un jeton JWT.
 */
@Component
@RequiredArgsConstructor
public class OAuth2SuccessHandler extends SimpleUrlAuthenticationSuccessHandler {

    private final UtilisateurRepository utilisateurRepository;
    private final ProfilDonneurRepository profilDonneurRepository;
    private final JwtService jwtService;

    @Value("${app.frontend.url}")
    private String frontendUrl;

    @Override
    public void onAuthenticationSuccess(HttpServletRequest request, HttpServletResponse response,
                                         Authentication authentication) throws IOException, ServletException {

        OAuth2User oAuth2User = (OAuth2User) authentication.getPrincipal();
        String email = oAuth2User.getAttribute("email");
        String nom = oAuth2User.getAttribute("name");

        Utilisateur utilisateur = utilisateurRepository.findByEmail(email).orElseGet(() -> {
            Utilisateur nouveau = Utilisateur.builder()
                    .nom(nom != null ? nom : email)
                    .email(email)
                    .motDePasse("")
                    .methodeConnexion(MethodeConnexion.GOOGLE)
                    .role(Role.DONNEUR)
                    .compteActif(true)
                    .dateCreation(LocalDateTime.now())
                    .build();
            Utilisateur enregistre = utilisateurRepository.save(nouveau);
            ProfilDonneur profil = ProfilDonneur.builder()
                    .utilisateur(enregistre)
                    .build();
            profilDonneurRepository.save(profil);
            return enregistre;
        });

        utilisateur.setDerniereConnexion(LocalDateTime.now());
        utilisateurRepository.save(utilisateur);

        UtilisateurPrincipal principal = new UtilisateurPrincipal(utilisateur);
        String token = jwtService.genererToken(principal);

        String redirectUrl = frontendUrl + "/connexion-google-succes?token=" + token;
        getRedirectStrategy().sendRedirect(request, response, redirectUrl);
    }
}
