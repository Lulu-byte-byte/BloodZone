package com.bloodzone.service;

import com.bloodzone.dto.auth.*;
import com.bloodzone.entity.*;
import com.bloodzone.entity.enums.*;
import com.bloodzone.exception.RegleMetierException;
import com.bloodzone.repository.*;
import com.bloodzone.security.JwtService;
import com.bloodzone.security.UtilisateurPrincipal;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.security.SecureRandom;
import java.time.Clock;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Locale;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class AuthService {

    private static final int DUREE_VALIDITE_CODE_MINUTES = 15;
    private static final int TENTATIVES_MAX = 5;
    private static final int SECONDES_ENTRE_CODES = 60;
    private static final SecureRandom ALEATOIRE = new SecureRandom();

    private final UtilisateurRepository utilisateurRepository;
    private final ProfilDonneurRepository profilDonneurRepository;
    private final ProfilEtablissementRepository profilEtablissementRepository;
    private final CodeActivationRepository codeActivationRepository;
    private final PasswordEncoder passwordEncoder;
    private final EmailService emailService;
    private final JwtService jwtService;
    private final NotificationService notificationService;
    private final Clock horloge;

    @Transactional
    public MessageResponse inscrire(InscriptionRequest req) {
        String email = req.getEmail().trim().toLowerCase(Locale.ROOT);
        if (utilisateurRepository.existsByEmailIgnoreCase(email)) {
            throw new RegleMetierException("Un compte existe déjà avec cet email");
        }
        if (req.getRole() == Role.COORDINATEUR) {
            throw new RegleMetierException("L'inscription directe en tant que coordinateur n'est pas autorisée");
        }
        if (req.getRole() == Role.ETABLISSEMENT && (vide(req.getNomEtablissement()) || vide(req.getVille()) || vide(req.getTelephone()))) {
            throw new RegleMetierException("Le nom, la ville et le téléphone de l'établissement sont obligatoires");
        }

        Utilisateur utilisateur = utilisateurRepository.save(Utilisateur.builder()
                .nom(req.getNom().trim())
                .email(email)
                .motDePasse(passwordEncoder.encode(req.getMotDePasse()))
                .methodeConnexion(MethodeConnexion.EMAIL)
                .role(req.getRole())
                .compteActif(false)
                .dateCreation(LocalDateTime.now(horloge))
                .build());

        if (req.getRole() == Role.DONNEUR) {
            profilDonneurRepository.save(ProfilDonneur.builder().utilisateur(utilisateur).ville(req.getVille()).build());
        } else {
            profilEtablissementRepository.save(ProfilEtablissement.builder()
                    .utilisateur(utilisateur)
                    .nomEtablissement(req.getNomEtablissement().trim())
                    .typeEtablissement("BANQUE_DE_SANG".equals(req.getTypeEtablissement())
                            ? TypeEtablissement.BANQUE_DE_SANG : TypeEtablissement.HOPITAL)
                    .ville(req.getVille().trim())
                    .adresse(req.getAdresse())
                    .telephone(req.getTelephone())
                    .statutValidation(StatutValidation.EN_ATTENTE)
                    .build());
            utilisateurRepository.findByRole(Role.COORDINATEUR).forEach(c -> notificationService.creer(c,
                    req.getNomEtablissement().trim() + " (" + req.getVille().trim() + ") demande à rejoindre le réseau.",
                    TypeNotification.INFO, "/coordinateur/utilisateurs"));
        }
        envoyerCode(utilisateur, ObjetCode.ACTIVATION);
        return new MessageResponse("Compte créé. Un code d'activation a été envoyé par email.");
    }

    private static boolean vide(String texte) {
        return texte == null || texte.isBlank();
    }

    // ---------------------------------------------------------------- Codes reçus par email

    private Optional<CodeActivation> dernierCode(Utilisateur utilisateur, ObjetCode objet) {
        return codeActivationRepository.findByUtilisateurAndUtiliseFalseOrderByDateGenerationDesc(utilisateur).stream()
                .filter(c -> (c.getObjet() == null ? ObjetCode.ACTIVATION : c.getObjet()) == objet)
                .findFirst();
    }

    private boolean codeTropRecent(Utilisateur utilisateur, ObjetCode objet) {
        LocalDateTime limite = LocalDateTime.now(horloge).minusSeconds(SECONDES_ENTRE_CODES);
        return dernierCode(utilisateur, objet).filter(c -> c.getDateGeneration().isAfter(limite)).isPresent();
    }

    private void envoyerCode(Utilisateur utilisateur, ObjetCode objet) {
        String code = String.format("%06d", ALEATOIRE.nextInt(1_000_000));
        LocalDateTime maintenant = LocalDateTime.now(horloge);
        LocalDateTime expiration = maintenant.plusMinutes(DUREE_VALIDITE_CODE_MINUTES);
        codeActivationRepository.save(CodeActivation.builder()
                .code(code)
                .objet(objet)
                .tentatives(0)
                .dateGeneration(maintenant)
                .dateExpiration(expiration)
                .utilise(false)
                .utilisateur(utilisateur)
                .build());
        emailService.envoyerCode(utilisateur.getEmail(), utilisateur.getNom(), code, expiration,
                objet == ObjetCode.ACTIVATION ? TypeEmail.ACTIVATION : TypeEmail.MOT_DE_PASSE);
    }

    private void consommerCode(Utilisateur utilisateur, ObjetCode objet, String saisi) {
        CodeActivation code = dernierCode(utilisateur, objet)
                .orElseThrow(() -> new RegleMetierException("Code incorrect ou expiré. Demandez-en un nouveau."));
        int tentatives = code.getTentatives() == null ? 0 : code.getTentatives();
        if (tentatives >= TENTATIVES_MAX || code.getDateExpiration().isBefore(LocalDateTime.now(horloge))) {
            throw new RegleMetierException("Code incorrect ou expiré. Demandez-en un nouveau.");
        }
        if (!code.getCode().equals(saisi.trim())) {
            code.setTentatives(tentatives + 1);
            codeActivationRepository.save(code);
            throw new RegleMetierException("Code incorrect ou expiré. Demandez-en un nouveau.");
        }
        code.setUtilise(true);
        codeActivationRepository.save(code);
    }

    /** noRollbackFor : le compteur de tentatives doit être conservé quand le code est faux. */
    @Transactional(noRollbackFor = RegleMetierException.class)
    public MessageResponse verifierCode(VerificationCodeRequest req) {
        Utilisateur utilisateur = utilisateurRepository.findByEmailIgnoreCase(req.getEmail().trim())
                .orElseThrow(() -> new RegleMetierException("Code incorrect ou expiré. Demandez-en un nouveau."));
        if (utilisateur.estSuspendu()) throw new RegleMetierException("Ce compte est suspendu. Contactez le coordinateur.");
        consommerCode(utilisateur, ObjetCode.ACTIVATION, req.getCode());
        utilisateur.setCompteActif(true);
        utilisateurRepository.save(utilisateur);
        return new MessageResponse("Compte activé avec succès. Vous pouvez maintenant vous connecter.");
    }

    @Transactional
    public MessageResponse renvoyerCode(RenvoiCodeRequest req) {
        utilisateurRepository.findByEmailIgnoreCase(req.getEmail().trim())
                .filter(u -> !u.isCompteActif() && !u.estSuspendu())
                .ifPresent(u -> {
                    if (codeTropRecent(u, ObjetCode.ACTIVATION)) throw new RegleMetierException("Patientez une minute avant de redemander un code");
                    envoyerCode(u, ObjetCode.ACTIVATION);
                });
        return new MessageResponse("Si un compte attend son activation, un nouveau code vient d'être envoyé.");
    }

    @Transactional
    public MessageResponse demanderNouveauMotDePasse(RenvoiCodeRequest req) {
        utilisateurRepository.findByEmailIgnoreCase(req.getEmail().trim())
                .filter(u -> u.getMethodeConnexion() == MethodeConnexion.EMAIL && !u.estSuspendu())
                .filter(u -> !codeTropRecent(u, ObjetCode.MOT_DE_PASSE))
                .ifPresent(u -> envoyerCode(u, ObjetCode.MOT_DE_PASSE));
        // Même réponse dans tous les cas, pour ne pas révéler qui est inscrit
        return new MessageResponse("Si un compte existe avec cet email, un code vient d'être envoyé.");
    }

    @Transactional(noRollbackFor = RegleMetierException.class)
    public MessageResponse reinitialiser(ReinitialisationRequest req) {
        Utilisateur utilisateur = utilisateurRepository.findByEmailIgnoreCase(req.getEmail().trim())
                .filter(u -> u.getMethodeConnexion() == MethodeConnexion.EMAIL && !u.estSuspendu())
                .orElseThrow(() -> new RegleMetierException("Code incorrect ou expiré. Demandez-en un nouveau."));
        consommerCode(utilisateur, ObjetCode.MOT_DE_PASSE, req.getCode());
        utilisateur.setMotDePasse(passwordEncoder.encode(req.getMotDePasse()));
        utilisateur.setCompteActif(true); // le code prouve que l'adresse lui appartient
        utilisateurRepository.save(utilisateur);
        return new MessageResponse("Mot de passe modifié. Vous pouvez vous connecter.");
    }

    // ---------------------------------------------------------------- Connexion

    @Transactional
    public AuthResponse connecter(ConnexionRequest req) {
        Utilisateur utilisateur = utilisateurRepository.findByEmailIgnoreCase(req.getEmail().trim())
                .orElseThrow(() -> new BadCredentialsException("Email ou mot de passe incorrect"));
        if (utilisateur.getMethodeConnexion() == MethodeConnexion.GOOGLE) {
            throw new RegleMetierException("Ce compte utilise la connexion Google");
        }
        // Le mot de passe d'abord : l'état du compte n'est révélé qu'à son propriétaire
        if (!passwordEncoder.matches(req.getMotDePasse(), utilisateur.getMotDePasse())) {
            throw new BadCredentialsException("Email ou mot de passe incorrect");
        }
        motifRefus(utilisateur).ifPresent(motif -> {
            throw new RegleMetierException(motif);
        });
        return ouvrirSession(utilisateur);
    }

    /** Règle commune à la connexion par mot de passe et par Google. */
    public Optional<String> motifRefus(Utilisateur utilisateur) {
        if (utilisateur.estSuspendu()) return Optional.of("Ce compte est suspendu. Contactez le coordinateur.");
        if (!utilisateur.isCompteActif()) return Optional.of("Compte non activé. Saisissez le code reçu par email.");
        if (utilisateur.getRole() == Role.ETABLISSEMENT) {
            StatutValidation statut = profilEtablissementRepository.findByUtilisateur(utilisateur)
                    .map(ProfilEtablissement::getStatutValidation).orElse(StatutValidation.EN_ATTENTE);
            if (statut == StatutValidation.EN_ATTENTE) {
                return Optional.of("Votre établissement est en attente de validation par un coordinateur");
            }
            if (statut == StatutValidation.REJETE) {
                return Optional.of("Votre établissement n'a pas été accepté dans le réseau. Contactez le coordinateur.");
            }
        }
        return Optional.empty();
    }

    public AuthResponse ouvrirSession(Utilisateur utilisateur) {
        utilisateur.setDerniereConnexion(LocalDateTime.now(horloge));
        utilisateurRepository.save(utilisateur);
        return AuthResponse.builder()
                .token(jwtService.genererToken(new UtilisateurPrincipal(utilisateur)))
                .nom(utilisateur.getNom())
                .email(utilisateur.getEmail())
                .role(utilisateur.getRole().name())
                .build();
    }

    /** Google a déjà vérifié l'adresse : le compte est créé, ou activé s'il attendait son code. */
    @Transactional
    public Utilisateur utilisateurGoogle(String email, String nom) {
        Utilisateur utilisateur = utilisateurRepository.findByEmailIgnoreCase(email).orElseGet(() -> {
            Utilisateur nouveau = utilisateurRepository.save(Utilisateur.builder()
                    .nom(nom != null ? nom : email)
                    .email(email.toLowerCase(Locale.ROOT))
                    .motDePasse("")
                    .methodeConnexion(MethodeConnexion.GOOGLE)
                    .role(Role.DONNEUR)
                    .compteActif(true)
                    .dateCreation(LocalDateTime.now(horloge))
                    .build());
            profilDonneurRepository.save(ProfilDonneur.builder().utilisateur(nouveau).build());
            return nouveau;
        });
        if (!utilisateur.isCompteActif() && !utilisateur.estSuspendu()) {
            // Personne n'avait prouvé détenir cette adresse : l'ancien mot de passe ne doit pas survivre
            utilisateur.setMotDePasse("");
            utilisateur.setMethodeConnexion(MethodeConnexion.GOOGLE);
            utilisateur.setCompteActif(true);
            utilisateurRepository.save(utilisateur);
        }
        return utilisateur;
    }
}
