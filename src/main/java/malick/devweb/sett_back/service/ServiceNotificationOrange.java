package malick.devweb.sett_back.service;

import malick.devweb.sett_back.core.interfaces.EnvoiNotification;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.HashMap;
import java.util.Map;

/**
 * Implémentation Orange Money du service de notification SMS
 * Utilise l'API Orange Money pour l'envoi réel de SMS
 */
@Service
@ConditionalOnProperty(value = "app.notification.provider", havingValue = "orange")
public class ServiceNotificationOrange implements EnvoiNotification {

  @Value("${app.notification.orange.api-key:}")
  private String apiKey;

  @Value("${app.notification.orange.api-url:https://api.orange.com}")
  private String apiUrl;

  @Value("${app.notification.orange.sender-name:SETT}")
  private String senderName;

  private final RestTemplate restTemplate;

  public ServiceNotificationOrange() {
    this.restTemplate = new RestTemplate();
  }

  @Override
  public boolean envoyerSMS(String numeroTelephone, String message) {
    try {
      // Validation des paramètres
      if (apiKey == null || apiKey.isEmpty()) {
        System.err.println("❌ [ORANGE SMS] Clé API non configurée");
        return false;
      }

      // Préparation de la requête
      HttpHeaders headers = new HttpHeaders();
      headers.setContentType(MediaType.APPLICATION_JSON);
      headers.setBearerAuth(apiKey);

      Map<String, Object> requestBody = new HashMap<>();
      requestBody.put("sender", senderName);
      requestBody.put("recipient", numeroTelephone);
      requestBody.put("message", message);

      HttpEntity<Map<String, Object>> entity = new HttpEntity<>(requestBody, headers);

      // Envoi de la requête
      String url = apiUrl + "/sms/v1/send";
      ResponseEntity<String> response = restTemplate.postForEntity(url, entity, String.class);

      if (response.getStatusCode() == HttpStatus.OK || response.getStatusCode() == HttpStatus.CREATED) {
        System.out.println("✅ [ORANGE SMS] SMS envoyé avec succès vers: " + masquerNumero(numeroTelephone));
        return true;
      } else {
        System.err.println("❌ [ORANGE SMS] Échec envoi SMS - Status: " + response.getStatusCode());
        System.err.println("❌ [ORANGE SMS] Réponse: " + response.getBody());
        return false;
      }

    } catch (Exception e) {
      System.err.println("❌ [ORANGE SMS] Erreur lors de l'envoi: " + e.getMessage());
      return false;
    }
  }

  @Override
  public boolean envoyerEmail(String email, String sujet, String contenu) {
    // Orange ne fournit pas d'API email, on utilise le service console
    System.out.println("⚠️ [ORANGE] Service email non disponible, utilisation du mode console");
    return new ServiceNotificationConsole().envoyerEmail(email, sujet, contenu);
  }

  @Override
  public boolean estOperationnel() {
    try {
      // Test de connectivité basique
      return apiKey != null && !apiKey.isEmpty();
    } catch (Exception e) {
      return false;
    }
  }

  @Override
  public String getNomFournisseur() {
    return "Orange Money API";
  }

  /**
   * Masque partiellement le numéro pour les logs
   */
  private String masquerNumero(String numero) {
    if (numero == null || numero.length() < 7) {
      return "***";
    }
    return numero.substring(0, Math.min(6, numero.length())) + "***" +
        numero.substring(Math.max(0, numero.length() - 3));
  }
}
