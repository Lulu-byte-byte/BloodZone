package com.bloodzone.service;

import com.bloodzone.dto.auth.*;
import com.bloodzone.entity.*;
import com.bloodzone.entity.enums.*;
import com.bloodzone.exception.RegleMetierException;
import com.bloodzone.repository.*;
import com.bloodzone.security.JwtService;
import com.bloodzone.security.UtilisateurPrincipal;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.security.SecureRandom;
import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UtilisateurRepository utilisateurRepository;
    private final ProfilDonneurRepository profilDonneurRepository;
    private final ProfilEtablissementRepository profilEtablissementRepository;
    private final CodeActivationRepository codeActivationRepository;
    private final PasswordEncoder passwordEncoder;
    private final EmailService emailService;
    private final JwtService jwtService;
    private final AuthenticationManager authenticationManager;

    private static final int DUREE_VALIDITE_CODE_MINUTES = 15;

    @Transactional
    public MessageResponse inscrire(InscriptionRequest req) {
        if (utilisateurRepository.existsByEmail(req.getEmail())) {
            throw new RegleMetierException("Un compte existe déjà avec cet email");
        }

        Utilisateur utilisateur = Utilisateur.builder()
                .nom(req.getNom())
                .email(req.getEmail())
                .motDePasse(passwordEncoder.encode(req.getMotDePasse()))
                .methodeConnexion(MethodeConnexion.EMAIL)
                .role(req.getRole())
                .compteActif(false)
                .dateCreation(LocalDateTime.now())
                .build();
        utilisateur = utilisateurRepository.save(utilisateur);

        if (req.getRole() == Role.DONNEUR) {
            ProfilDonneur profil = ProfilDonneur.builder().utilisateur(utilisateur).build();
            profilDonneurRepository.save(profil);
        } else if (req.getRole() == Role.ETABLISSEMENT) {
            TypeEtablissement type;
            try {
                type = TypeEtablissement.valueOf(req.getTypeEtablissement());
            } catch (Exception e) {
                type = TypeEtablissement.HOPITAL;
            }
            ProfilEtablissement profil = ProfilEtablissement.builder()
                    .utilisateur(utilisateur)
                    .nomEtablissement(req.getNomEtablissement())
                    .typeEtablissement(type)
                    .ville(req.getVille())
                    .adresse(req.getAdresse())
                    .telephone(req.getTelephone())
                    .statutValidation(StatutValidation.EN_ATTENTE)
                    .build();
            profilEtablissementRepository.save(profil);
        } else {
            throw new RegleMetierException("L'inscription directe en tant que coordinateur n'est pas autorisée");
        }

        genererEtEnvoyerCode(utilisateur);

        return new MessageResponse("Compte créé. Un code d'activation a été envoyé par email.");
    }

    private void genererEtEnvoyerCode(Utilisateur utilisateur) {
        String code = genererCodeNumerique();
        LocalDateTime expiration = LocalDateTime.now().plusMinutes(DUREE_VALIDITE_CODE_MINUTES);

        CodeActivation codeActivation = CodeActivation.builder()
                .code(code)
                .dateGeneration(LocalDateTime.now())
                .dateExpiration(expiration)
                .utilise(false)
                .utilisateur(utilisateur)
                .build();
        codeActivationRepository.save(codeActivation);

        emailService.envoyerCodeActivation(utilisateur.getEmail(), utilisateur.getNom(), code, expiration);
    }

    private String genererCodeNumerique() {
        SecureRandom random = new SecureRandom();
        int code = 100000 + random.nextInt(900000);
        return String.valueOf(code);
    }

    @Transactional
    public MessageResponse verifierCode(VerificationCodeRequest req) {
        Utilisateur utilisateur = utilisateurRepository.findByEmail(req.getEmail())
                .orElseThrow(() -> new RegleMetierException("Aucun compte trouvé pour cet email"));

        CodeActivation codeActivation = codeActivationRepository
                .findTopByUtilisateurAndUtiliseFalseOrderByDateGenerationDesc(utilisateur)
                .orElseThrow(() -> new RegleMetierException("Aucun code actif. Merci d'en redemander un."));

        if (!codeActivation.getCode().equals(req.getCode())) {
            throw new RegleMetierException("Code incorrect");
        }
        if (codeActivation.getDateExpiration().isBefore(LocalDateTime.now())) {
            throw new RegleMetierException("Ce code a expiré. Merci d'en redemander un nouveau.");
        }

        codeActivation.setUtilise(true);
        codeActivationRepository.save(codeActivation);

        utilisateur.setCompteActif(true);
        utilisateurRepository.save(utilisateur);

        return new MessageResponse("Compte activé avec succès. Vous pouvez maintenant vous connecter.");
    }

    @Transactional
    public MessageResponse renvoyerCode(RenvoiCodeRequest req) {
        Utilisateur utilisateur = utilisateurRepository.findByEmail(req.getEmail())
                .orElseThrow(() -> new RegleMetierException("Aucun compte trouvé pour cet email"));
        if (utilisateur.isCompteActif()) {
            throw new RegleMetierException("Ce compte est déjà actif");
        }
        genererEtEnvoyerCode(utilisateur);
        return new MessageResponse("Un nouveau code a été envoyé.");
    }

    public AuthResponse connecter(ConnexionRequest req) {
        Utilisateur utilisateur = utilisateurRepository.findByEmail(req.getEmail())
                .orElseThrow(() -> new RegleMetierException("Email ou mot de passe incorrect"));

        if (utilisateur.getMethodeConnexion() == MethodeConnexion.GOOGLE) {
            throw new RegleMetierException("Ce compte utilise la connexion Google");
        }
        if (!utilisateur.isCompteActif()) {
            throw new RegleMetierException("Compte non activé. Vérifiez votre code d'activation.");
        }
        if (utilisateur.getRole() == Role.ETABLISSEMENT) {
            ProfilEtablissement profil = profilEtablissementRepository.findByUtilisateur(utilisateur)
                    .orElseThrow(() -> new RegleMetierException("Profil établissement introuvable"));
            if (profil.getStatutValidation() == StatutValidation.EN_ATTENTE) {
                throw new RegleMetierException("Votre établissement est en attente de validation par un coordinateur");
            }
            if (profil.getStatutValidation() == StatutValidation.REJETE) {
                throw new RegleMetierException("Votre établissement a été rejeté. Contactez le support.");
            }
        }

        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(req.getEmail(), req.getMotDePasse()));

        utilisateur.setDerniereConnexion(LocalDateTime.now());
        utilisateurRepository.save(utilisateur);

        UtilisateurPrincipal principal = new UtilisateurPrincipal(utilisateur);
        String token = jwtService.genererToken(principal);

        return AuthResponse.builder()
                .token(token)
                .nom(utilisateur.getNom())
                .email(utilisateur.getEmail())
                .role(utilisateur.getRole().name())
                .build();
    }
}
