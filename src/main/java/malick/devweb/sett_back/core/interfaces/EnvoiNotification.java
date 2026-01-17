package malick.devweb.sett_back.core.interfaces;

/**
 * Interface pour l'envoi de notifications (SMS, Email)
 * Permet de découpler l'implémentation et faciliter les tests/changements
 */
public interface EnvoiNotification {

  /**
   * Envoie un SMS
   * 
   * @param numeroTelephone Numéro de téléphone destinataire
   * @param message         Contenu du message
   * @return true si l'envoi a réussi, false sinon
   */
  boolean envoyerSMS(String numeroTelephone, String message);

  /**
   * Envoie un email
   * 
   * @param email   Email destinataire
   * @param sujet   Sujet de l'email
   * @param contenu Contenu de l'email (peut être HTML)
   * @return true si l'envoi a réussi, false sinon
   */
  boolean envoyerEmail(String email, String sujet, String contenu);

  /**
   * Vérifie si le service est opérationnel
   * 
   * @return true si le service est disponible
   */
  boolean estOperationnel();

  /**
   * Retourne le nom du fournisseur de service
   * 
   * @return nom du service (Orange, Console, etc.)
   */
  String getNomFournisseur();
}
