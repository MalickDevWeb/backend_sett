package malick.devweb.sett_back.service;

import malick.devweb.sett_back.core.abstractClasse.UtilisateurAbstrait;
import malick.devweb.sett_back.dto.reponses.ReponseAuthentification;
import malick.devweb.sett_back.dto.requetes.RequeteAuthentification;
import malick.devweb.sett_back.dto.requetes.RequeteInitAuthentification;
import malick.devweb.sett_back.entity.Admin;
import malick.devweb.sett_back.entity.Agent;
import malick.devweb.sett_back.entity.Client;
import malick.devweb.sett_back.repository.AdminRepository;
import malick.devweb.sett_back.entity.OTP;
import malick.devweb.sett_back.entity.RoleUtilisateur;
import malick.devweb.sett_back.entity.enums.RoleUtilisateurEnum;
import malick.devweb.sett_back.evens.EvenementOtpEnvoye;
import malick.devweb.sett_back.exception.ExceptionAuthentification;
import malick.devweb.sett_back.exception.ExceptionRessourceNonTrouvee;
import malick.devweb.sett_back.repository.ClientRepository;
import malick.devweb.sett_back.repository.OTPRepository;
import malick.devweb.sett_back.repository.RoleUtilisateurRepository;
import malick.devweb.sett_back.repository.UtilisateurRepository;
import malick.devweb.sett_back.security.JwtUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class ServiceAuthentification {

  @Autowired
  private AuthenticationManager authenticationManager;

  @Autowired
  private UtilisateurRepository utilisateurRepository;

  @Autowired
  private OTPRepository otpRepository;

  @Autowired
  private JwtUtil jwtUtil;

  @Autowired
  private ClientRepository clientRepository;

  @Autowired
  private AdminRepository adminRepository;

  @Autowired
  private RoleUtilisateurRepository roleUtilisateurRepository;

  @Autowired
  private ServiceOTP serviceOTP;

  @Autowired
  private ApplicationEventPublisher eventPublisher;

  /**
   * Trouve un utilisateur par email ou numéro de téléphone
   */
  private Optional<UtilisateurAbstrait> findUtilisateurByIdentifiant(String identifiant) {
    // Vérifier si c'est un email (contient @)
    if (identifiant.contains("@")) {
      Optional<UtilisateurAbstrait> user = utilisateurRepository.findByEmail(identifiant);
      if (user.isPresent()) {
        return user;
      }
      // Vérifier aussi dans les admins (pour les emails admin)
      return adminRepository.findByEmail(identifiant).map(admin -> admin);
    } else {
      // Sinon, c'est un numéro de téléphone
      Optional<UtilisateurAbstrait> user = utilisateurRepository.findByNumeroTelephone(identifiant);
      if (user.isPresent()) {
        return user;
      }
      // Vérifier aussi dans les admins (pour les numéros admin)
      return adminRepository.findByNumeroTelephone(identifiant).map(admin -> admin);
    }
  }

  /**
   * Initialise l'authentification (inscription ou connexion)
   * Envoie un OTP selon que l'utilisateur existe ou non
   */
  @Transactional
  public String initialiserAuthentification(RequeteInitAuthentification requete) {
    String identifiant = requete.getIdentifiant();

    // Vérifier si l'utilisateur existe déjà
    Optional<UtilisateurAbstrait> utilisateurExistant = findUtilisateurByIdentifiant(identifiant);

    if (utilisateurExistant.isPresent()) {
      // Utilisateur existe : envoyer OTP pour connexion
      UtilisateurAbstrait utilisateur = utilisateurExistant.get();
      String codeOtp = serviceOTP.envoyerOTP(utilisateur.getNumeroTelephone(), "CONNEXION");

      // Publier l'événement d'envoi d'OTP
      eventPublisher.publishEvent(new EvenementOtpEnvoye(
          utilisateur.getNumeroTelephone(),
          codeOtp,
          "CONNEXION"));

      return "OTP envoyé pour connexion à votre compte existant";
    } else {
      // Utilisateur n'existe pas : envoyer OTP pour inscription
      // Pour l'inscription, on utilise directement l'identifiant fourni
      String numeroTelephone;
      String email = null;

      if (requete.isEmail()) {
        // Si c'est un email, on ne peut pas envoyer SMS, donc on utilise un numéro
        // temporaire
        // En production, il faudrait demander le numéro de téléphone séparément
        if (identifiant.contains("admin")) {
          numeroTelephone = "+221771234568"; // Numéro temporaire pour les admins
        } else {
          numeroTelephone = "+221771234567"; // Numéro temporaire pour les autres emails
        }
        email = identifiant;
      } else {
        numeroTelephone = identifiant;
      }

      String codeOtp = serviceOTP.envoyerOTP(numeroTelephone, "INSCRIPTION");

      // Publier l'événement d'envoi d'OTP
      eventPublisher.publishEvent(new EvenementOtpEnvoye(
          numeroTelephone,
          codeOtp,
          "INSCRIPTION"));

      return "OTP envoyé pour créer votre nouveau compte";
    }
  }

  /**
   * Crée automatiquement un client ou admin lors de l'inscription
   */
  private UtilisateurAbstrait creerUtilisateurAutomatiquement(String identifiant, String numeroTelephone) {
    if (identifiant.contains("@") && identifiant.contains("admin")) {
      // Créer un admin si l'email contient "admin"
      return creerAdminAutomatiquement(identifiant, numeroTelephone);
    } else {
      // Créer un client sinon
      return creerClientAutomatiquement(identifiant, numeroTelephone);
    }
  }

  /**
   * Crée automatiquement un client lors de l'inscription
   */
  private Client creerClientAutomatiquement(String identifiant, String numeroTelephone) {
    Client client;

    if (identifiant.contains("@")) {
      // C'est un email : utiliser le numéro de téléphone fourni
      client = new Client("Utilisateur", identifiant, numeroTelephone);
    } else {
      // C'est un numéro de téléphone : générer un email temporaire
      String email;
      do {
        email = "user" + String.format("%06d", (int) (Math.random() * 1000000)) + "@temp.sett.sn";
      } while (utilisateurRepository.findByEmail(email).isPresent());

      client = new Client("Utilisateur", email, numeroTelephone);
    }

    client.verifierCompte(); // Marquer comme vérifié car l'OTP a été validé

    // Assigner le rôle CLIENT
    RoleUtilisateur roleClient = roleUtilisateurRepository.findByRole(RoleUtilisateurEnum.CLIENT)
        .orElseThrow(() -> new RuntimeException("Rôle CLIENT non trouvé"));
    client.ajouterRole(roleClient);

    return clientRepository.save(client);
  }

  /**
   * Crée automatiquement un admin lors de l'inscription
   */
  private Admin creerAdminAutomatiquement(String email, String numeroTelephone) {
    Admin admin = new Admin("Administrateur", email, "admin123"); // Mot de passe temporaire
    admin.setNumeroTelephone(numeroTelephone);
    admin.promouvoirSuperAdmin(); // Donner tous les droits

    // Assigner le rôle ADMIN
    RoleUtilisateur roleAdmin = roleUtilisateurRepository.findByRole(RoleUtilisateurEnum.ADMIN)
        .orElseThrow(() -> new RuntimeException("Rôle ADMIN non trouvé"));
    admin.ajouterRole(roleAdmin);

    return adminRepository.save(admin);
  }

  /**
   * Assigne un rôle par défaut à un utilisateur s'il n'en a pas
   */
  private void assignerRoleParDefaut(UtilisateurAbstrait utilisateur) {
    if (utilisateur.getRoles().isEmpty()) {
      RoleUtilisateur roleParDefaut;

      // Déterminer le rôle selon le type d'utilisateur
      if (utilisateur instanceof Client) {
        roleParDefaut = roleUtilisateurRepository.findByRole(RoleUtilisateurEnum.CLIENT)
            .orElseThrow(() -> new RuntimeException("Rôle CLIENT non trouvé"));
      } else if (utilisateur instanceof Agent) {
        roleParDefaut = roleUtilisateurRepository.findByRole(RoleUtilisateurEnum.AGENT)
            .orElseThrow(() -> new RuntimeException("Rôle AGENT non trouvé"));
      } else if (utilisateur instanceof Admin) {
        roleParDefaut = roleUtilisateurRepository.findByRole(RoleUtilisateurEnum.ADMIN)
            .orElseThrow(() -> new RuntimeException("Rôle ADMIN non trouvé"));
      } else {
        // Par défaut, rôle CLIENT
        roleParDefaut = roleUtilisateurRepository.findByRole(RoleUtilisateurEnum.CLIENT)
            .orElseThrow(() -> new RuntimeException("Rôle CLIENT non trouvé"));
      }

      utilisateur.ajouterRole(roleParDefaut);
      utilisateurRepository.save(utilisateur);
      System.out.println(
          "✅ Rôle " + roleParDefaut.getRole() + " assigné à l'utilisateur existant: " + utilisateur.getEmail());
    }
  }

  /**
   * Authentifie un utilisateur avec OTP
   * Crée automatiquement un client si l'utilisateur n'existe pas (pour
   * l'inscription)
   */
  @Transactional
  public ReponseAuthentification authentifier(RequeteAuthentification requete) {
    // Trouver l'utilisateur par email ou numéro de téléphone
    Optional<UtilisateurAbstrait> utilisateurOpt = findUtilisateurByIdentifiant(requete.getIdentifiant());
    UtilisateurAbstrait utilisateur;

    if (!utilisateurOpt.isPresent()) {
      // Utilisateur n'existe pas : créer automatiquement un utilisateur (client ou
      // admin)
      // Déterminer le numéro de téléphone comme dans initialiserAuthentification
      String numeroTelephone;
      if (requete.getIdentifiant().contains("@")) {
        if (requete.getIdentifiant().contains("admin")) {
          numeroTelephone = "+221771234568"; // Numéro temporaire pour les admins
        } else {
          numeroTelephone = "+221771234567"; // Pour les autres emails
        }
      } else {
        numeroTelephone = requete.getIdentifiant();
      }
      utilisateur = creerUtilisateurAutomatiquement(requete.getIdentifiant(), numeroTelephone);
      System.out.println("✅ Nouvel utilisateur créé automatiquement: " + utilisateur.getEmail() + " ("
          + utilisateur.getTypeUtilisateur() + ")");
    } else {
      utilisateur = utilisateurOpt.get();
      // Assigner un rôle par défaut si l'utilisateur n'en a pas
      assignerRoleParDefaut(utilisateur);
    }

    // Utiliser le numéro de téléphone de l'utilisateur
    Optional<OTP> otpOpt = otpRepository.findByNumeroTelephoneAndCode(
        utilisateur.getNumeroTelephone(), requete.getCodeOtp());

    if (!otpOpt.isPresent()) {
      throw new ExceptionAuthentification("Code OTP invalide");
    }

    OTP otp = otpOpt.get();

    if (!otp.estValide()) {
      throw new ExceptionAuthentification("Code OTP expiré ou déjà utilisé");
    }

    // Marquer l'OTP comme utilisé
    otp.marquerCommeUtilise();
    otpRepository.save(otp);

    // Mettre à jour la dernière connexion
    utilisateur.setDateDerniereConnexion(LocalDateTime.now());
    utilisateurRepository.save(utilisateur);

    // Créer l'authentification avec UserDetailsImpl
    UserDetails userDetails = new org.springframework.security.core.userdetails.User(
        utilisateur.getEmail(),
        "",
        utilisateur.getRoles().stream()
            .map(role -> (GrantedAuthority) () -> "ROLE_" + role.getRole().name())
            .collect(Collectors.toList()));

    Authentication authentication = new UsernamePasswordAuthenticationToken(
        userDetails, null,
        userDetails.getAuthorities());

    SecurityContextHolder.getContext().setAuthentication(authentication);

    // Générer les tokens
    String token = jwtUtil.generateToken(authentication);
    String refreshToken = jwtUtil.generateRefreshTokenFromUsername(utilisateur.getEmail());

    // Collecter les rôles
    List<String> roles = utilisateur.getRoles().stream()
        .map(role -> role.getRole().name())
        .collect(Collectors.toList());

    return new ReponseAuthentification(
        token,
        refreshToken,
        utilisateur.getEmail(),
        utilisateur.getNomComplet(),
        utilisateur.getTypeUtilisateur(),
        roles);
  }

  /**
   * Rafraîchit le token d'accès
   */
  public ReponseAuthentification rafraichirToken(String refreshToken) {
    if (!jwtUtil.validateToken(refreshToken)) {
      throw new ExceptionAuthentification("Refresh token invalide");
    }

    String email = jwtUtil.getUsernameFromToken(refreshToken);

    Optional<UtilisateurAbstrait> utilisateurOpt = utilisateurRepository.findByEmail(email);
    if (!utilisateurOpt.isPresent()) {
      throw new ExceptionRessourceNonTrouvee("Utilisateur non trouvé");
    }

    UtilisateurAbstrait utilisateur = utilisateurOpt.get();

    // Créer l'authentification avec UserDetailsImpl
    UserDetails userDetails = new org.springframework.security.core.userdetails.User(
        utilisateur.getEmail(),
        "",
        utilisateur.getRoles().stream()
            .map(role -> (GrantedAuthority) () -> "ROLE_" + role.getRole().name())
            .collect(Collectors.toList()));

    Authentication authentication = new UsernamePasswordAuthenticationToken(
        userDetails, null,
        userDetails.getAuthorities());

    String newToken = jwtUtil.generateToken(authentication);

    List<String> roles = utilisateur.getRoles().stream()
        .map(role -> role.getRole().name())
        .collect(Collectors.toList());

    return new ReponseAuthentification(
        newToken,
        refreshToken, // Garder le même refresh token
        utilisateur.getEmail(),
        utilisateur.getNomComplet(),
        utilisateur.getTypeUtilisateur(),
        roles);
  }

  /**
   * Déconnecte l'utilisateur (invalide le contexte de sécurité)
   */
  public void deconnecter() {
    SecurityContextHolder.clearContext();
  }

  /**
   * Obtient l'utilisateur actuellement authentifié
   */
  public UtilisateurAbstrait getUtilisateurCourant() {
    Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
    if (authentication == null || !authentication.isAuthenticated()) {
      throw new ExceptionAuthentification("Utilisateur non authentifié");
    }

    String email = authentication.getName();
    return utilisateurRepository.findByEmail(email)
        .orElseThrow(() -> new ExceptionRessourceNonTrouvee("Utilisateur non trouvé"));
  }
}
