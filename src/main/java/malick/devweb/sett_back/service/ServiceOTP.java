package malick.devweb.sett_back.service;

import malick.devweb.sett_back.entity.OTP;
import malick.devweb.sett_back.exception.ExceptionAuthentification;
import malick.devweb.sett_back.repository.OTPRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Optional;
import java.util.Random;

@Service
public class ServiceOTP {

  @Autowired
  private OTPRepository otpRepository;

  private final Random random = new Random();
  private static final int OTP_LENGTH = 6;
  private static final long OTP_EXPIRATION_MINUTES = 5;

  /**
   * Génère un code OTP à 6 chiffres
   */
  private String genererCodeOTP() {
    return String.format("%06d", random.nextInt(999999));
  }

  /**
   * Envoie un OTP à un numéro de téléphone
   * En développement, retourne le code pour les tests
   * En production, utiliserait un service SMS
   */
  @Transactional
  public String envoyerOTP(String numeroTelephone, String typeOtp) {
    try {
      // Générer le code
      String code = genererCodeOTP();

      // Créer l'entité OTP
      OTP otp = new OTP();
      otp.setNumeroTelephone(numeroTelephone);
      otp.setCode(code);
      otp.setDateExpiration(LocalDateTime.now().plusMinutes(OTP_EXPIRATION_MINUTES));
      otp.setTypeOtp(typeOtp);
      otp.setEstUtilise(false);
      otp.setEstBloque(false);
      otp.setNombreTentatives(0);

      // Sauvegarder
      otpRepository.save(otp);

      // En développement, afficher le code pour les tests
      System.out.println("🔐 OTP généré: " + code + " pour " + numeroTelephone);

      // Écrire dans un fichier pour les tests automatisés
      try {
        java.nio.file.Files.write(java.nio.file.Paths.get("otp_debug.txt"), (code + "\n").getBytes(), java.nio.file.StandardOpenOption.CREATE, java.nio.file.StandardOpenOption.APPEND);
      } catch (Exception e) {
        // Ignorer les erreurs d'écriture
      }

      // TODO: En production, intégrer un service SMS réel
      // serviceNotification.envoyerSMS(numeroTelephone, "Votre code OTP: " + code);

      return code;
    } catch (Exception e) {
      throw new ExceptionAuthentification("Erreur lors de la génération de l'OTP: " + e.getMessage());
    }
  }

  /**
   * Envoie un OTP avec email (pour envoi SMS/Email en production)
   */
  @Transactional
  public String envoyerOTPAvecEmail(String numeroTelephone, String email, String typeOtp) {
    try {
      // Générer le code
      String code = genererCodeOTP();

      // Créer l'entité OTP avec email
      OTP otp = new OTP(numeroTelephone, code, typeOtp, email, null);

      // Sauvegarder
      otpRepository.save(otp);

      // En développement, afficher le code pour les tests
      System.out.println("🔐 OTP généré: " + code + " pour " + email + " (" + numeroTelephone + ")");

      return code;
    } catch (Exception e) {
      throw new ExceptionAuthentification("Erreur lors de la génération de l'OTP: " + e.getMessage());
    }
  }

  /**
   * Vérifie si un OTP est valide
   */
  public boolean verifierOTP(String numeroTelephone, String code) {
    Optional<OTP> otpOpt = otpRepository.findByNumeroTelephoneAndCode(numeroTelephone, code);

    if (!otpOpt.isPresent()) {
      throw new ExceptionAuthentification("Code OTP invalide");
    }

    OTP otp = otpOpt.get();

    // Vérifier si l'OTP est valide (non expiré, non utilisé, non bloqué)
    if (!otp.estValide()) {
      throw new ExceptionAuthentification("Code OTP expiré ou déjà utilisé");
    }

    return true;
  }

  /**
   * Marque un OTP comme utilisé
   */
  @Transactional
  public void marquerOTPCommeUtilise(String numeroTelephone, String code) {
    otpRepository.findByNumeroTelephoneAndCode(numeroTelephone, code)
        .ifPresent(otp -> {
          otp.marquerCommeUtilise();
          otpRepository.save(otp);
        });
  }

  /**
   * Enregistre une tentative échouée d'OTP
   */
  @Transactional
  public void enregistrerTentativeEchouee(String numeroTelephone, String code) {
    Optional<OTP> otpOpt = otpRepository.findByNumeroTelephoneAndCode(numeroTelephone, code);

    if (otpOpt.isPresent()) {
      OTP otp = otpOpt.get();
      otp.incrementerTentatives();
      otpRepository.save(otp);

      if (otp.getEstBloque()) {
        System.err.println("⚠️ OTP bloqué après " + otp.getNombreTentatives() + " tentatives pour " + numeroTelephone);
      }
    }
  }

  /**
   * Obtient le dernier OTP valide pour un numéro de téléphone
   */
  public Optional<OTP> obtenirDernierOTPValide(String numeroTelephone) {
    return otpRepository.findByNumeroTelephoneAndEstUtilise(numeroTelephone, false);
  }
}
