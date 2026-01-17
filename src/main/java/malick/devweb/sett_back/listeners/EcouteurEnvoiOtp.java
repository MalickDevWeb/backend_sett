package malick.devweb.sett_back.listeners;

import malick.devweb.sett_back.core.interfaces.EnvoiNotification;
import malick.devweb.sett_back.evens.EvenementOtpEnvoye;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

/**
 * Listener pour gérer l'envoi d'OTP lors d'événements
 * Écoute les événements EvenementOtpEnvoye et déclenche l'envoi via le service
 * de notification
 */
@Component
public class EcouteurEnvoiOtp {

  @Autowired
  private EnvoiNotification serviceNotification;

  /**
   * Gère l'envoi d'OTP lors de la réception d'un événement
   */
  @EventListener
  public void onOtpEnvoye(EvenementOtpEnvoye event) {
    try {
      System.out.println("📤 Envoi d'OTP - Type: " + event.getTypeOtp() +
          ", Destinataire: " + masquerDestinataire(event.getDestinataire()) +
          ", Via: " + (event.isEmail() ? "Email" : "SMS") +
          ", Service: " + serviceNotification.getNomFournisseur());

      // Vérifier que le service est opérationnel
      if (!serviceNotification.estOperationnel()) {
        System.err.println("❌ Service de notification non opérationnel");
        return;
      }

      // Préparer le message selon le type d'OTP
      String message = preparerMessageOtp(event.getCodeOtp(), event.getTypeOtp());

      // Envoyer via le service approprié
      boolean success;
      if (event.isEmail()) {
        String sujet = getSujetEmail(event.getTypeOtp());
        success = serviceNotification.envoyerEmail(event.getDestinataire(), sujet, message);
      } else {
        success = serviceNotification.envoyerSMS(event.getDestinataire(), message);
      }

      if (success) {
        System.out.println("✅ OTP envoyé avec succès");
      } else {
        System.err.println("❌ Échec de l'envoi d'OTP");
      }

    } catch (Exception e) {
      System.err.println("❌ Erreur lors de l'envoi d'OTP: " + e.getMessage());
      // TODO: Implémenter retry mechanism et notification admin
    }
  }

  /**
   * Prépare le message OTP selon le type
   */
  private String preparerMessageOtp(String codeOtp, String typeOtp) {
    switch (typeOtp) {
      case "INSCRIPTION":
        return String.format(
            "Bienvenue sur Sett Services !\n\n" +
                "Votre code de vérification est : %s\n\n" +
                "Ce code expire dans 5 minutes.",
            codeOtp);
      case "CONNEXION":
        return String.format(
            "Sett Services - Connexion\n\n" +
                "Votre code de vérification est : %s\n\n" +
                "Ce code expire dans 5 minutes.",
            codeOtp);
      case "REINITIALISATION":
        return String.format(
            "Sett Services - Réinitialisation\n\n" +
                "Votre code de vérification est : %s\n\n" +
                "Ce code expire dans 5 minutes.",
            codeOtp);
      default:
        return String.format(
            "Sett Services\n\n" +
                "Votre code de vérification est : %s\n\n" +
                "Ce code expire dans 5 minutes.",
            codeOtp);
    }
  }

  /**
   * Masque partiellement le destinataire pour les logs
   */
  private String masquerDestinataire(String destinataire) {
    if (destinataire.contains("@")) {
      // Email: masquer tout sauf le domaine
      int atIndex = destinataire.indexOf("@");
      String username = destinataire.substring(0, atIndex);
      String domain = destinataire.substring(atIndex);
      if (username.length() > 2) {
        return username.substring(0, 2) + "***" + domain;
      }
      return "***" + domain;
    } else {
      // Téléphone: masquer les chiffres du milieu
      if (destinataire.length() >= 10) {
        return destinataire.substring(0, 6) + "***" + destinataire.substring(destinataire.length() - 3);
      }
      return "***";
    }
  }

  /**
   * Retourne le sujet approprié pour les emails
   */
  private String getSujetEmail(String typeOtp) {
    switch (typeOtp) {
      case "INSCRIPTION":
        return "Bienvenue sur Sett Services - Code de vérification";
      case "CONNEXION":
        return "Sett Services - Code de connexion";
      case "REINITIALISATION":
        return "Sett Services - Réinitialisation de mot de passe";
      default:
        return "Sett Services - Code de vérification";
    }
  }
}
