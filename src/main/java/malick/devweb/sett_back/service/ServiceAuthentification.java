package malick.devweb.sett_back.service;

import malick.devweb.sett_back.core.abstractClasse.UtilisateurAbstrait;
import malick.devweb.sett_back.dto.reponses.ReponseAuthentification;
import malick.devweb.sett_back.dto.requetes.RequeteAuthentification;
import malick.devweb.sett_back.entity.OTP;
import malick.devweb.sett_back.exception.ExceptionAuthentification;
import malick.devweb.sett_back.exception.ExceptionRessourceNonTrouvee;
import malick.devweb.sett_back.repository.OTPRepository;
import malick.devweb.sett_back.repository.UtilisateurRepository;
import malick.devweb.sett_back.security.JwtUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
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

  /**
   * Trouve un utilisateur par email ou numéro de téléphone
   */
  private Optional<UtilisateurAbstrait> findUtilisateurByIdentifiant(String identifiant) {
    // Vérifier si c'est un email (contient @)
    if (identifiant.contains("@")) {
      return utilisateurRepository.findByEmail(identifiant);
    } else {
      // Sinon, c'est un numéro de téléphone
      return utilisateurRepository.findByNumeroTelephone(identifiant);
    }
  }

  /**
   * Authentifie un utilisateur avec OTP
   */
  @Transactional
  public ReponseAuthentification authentifier(RequeteAuthentification requete) {
    // Trouver l'utilisateur par email ou numéro de téléphone
    Optional<UtilisateurAbstrait> utilisateurOpt = findUtilisateurByIdentifiant(requete.getIdentifiant());
    if (!utilisateurOpt.isPresent()) {
      throw new ExceptionRessourceNonTrouvee("Utilisateur non trouvé");
    }

    UtilisateurAbstrait utilisateur = utilisateurOpt.get();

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
