package malick.devweb.sett_back.service;

import malick.devweb.sett_back.core.interfaces.EnvoiNotification;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Service;

/**
 * Implémentation console du service de notification
 * Utilisée pour les tests et le développement
 * Affiche les notifications dans les logs au lieu de les envoyer réellement
 */
@Service
@ConditionalOnProperty(value = "app.notification.provider", havingValue = "console", matchIfMissing = true)
public class ServiceNotificationConsole implements EnvoiNotification {

    @Override
    public boolean envoyerSMS(String numeroTelephone, String message) {
        System.out.println("📱 [CONSOLE SMS] Envoi simulé vers: " + masquerNumero(numeroTelephone));
        System.out.println("📱 [CONSOLE SMS] Message: " + message);
        System.out.println("📱 [CONSOLE SMS] Status: ✅ Simulé avec succès");
        return true;
    }

    @Override
    public boolean envoyerEmail(String email, String sujet, String contenu) {
        System.out.println("📧 [CONSOLE EMAIL] Envoi simulé vers: " + masquerEmail(email));
        System.out.println("📧 [CONSOLE EMAIL] Sujet: " + sujet);
        System.out.println("📧 [CONSOLE EMAIL] Contenu: " + contenu.substring(0, Math.min(contenu.length(), 100)) + "...");
        System.out.println("📧 [CONSOLE EMAIL] Status: ✅ Simulé avec succès");
        return true;
    }

    @Override
    public boolean estOperationnel() {
        return true; // Toujours opérationnel en mode console
    }

    @Override
    public String getNomFournisseur() {
        return "Console (Développement)";
    }

    /**
     * Masque partiellement le numéro de téléphone pour les logs
     */
    private String masquerNumero(String numero) {
        if (numero == null || numero.length() < 7) {
            return "***";
        }
        // Garde les 3 premiers chiffres + *** + 3 derniers
        return numero.substring(0, Math.min(6, numero.length())) + "***" +
               numero.substring(Math.max(0, numero.length() - 3));
    }

    /**
     * Masque partiellement l'email pour les logs
     */
    private String masquerEmail(String email) {
        if (email == null || !email.contains("@")) {
            return "***";
        }
        int atIndex = email.indexOf("@");
        String username = email.substring(0, atIndex);
        String domain = email.substring(atIndex);

        if (username.length() > 2) {
            return username.substring(0, 2) + "***" + domain;
        }
        return "***" + domain;
    }
}
