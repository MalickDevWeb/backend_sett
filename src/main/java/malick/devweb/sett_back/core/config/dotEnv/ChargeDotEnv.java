package malick.devweb.sett_back.core.config.dotEnv;

import io.github.cdimascio.dotenv.Dotenv;

public class ChargeDotEnv {

    public static void load() {
        try {
            // Charger le .env
            Dotenv dotenv = Dotenv.configure()
                    .ignoreIfMissing()
                    .load();

            if (dotenv != null) {
                dotenv.entries().forEach(entry -> {
                    if (entry.getKey() != null && entry.getValue() != null) {
                        System.setProperty(entry.getKey(), entry.getValue());
                    }
                });
            }

            // Vérification : afficher les variables
            System.out.println("DB_HOST=" + System.getProperty("DB_HOST"));
            System.out.println("DB_NAME=" + System.getProperty("DB_NAME"));
            System.out.println("DB_USER=" + System.getProperty("DB_USER"));
            System.out.println("DB_PASSWORD=" + System.getProperty("DB_PASSWORD"));

        } catch (Exception e) {
            System.err.println("Erreur lors du chargement du .env: " + e.getMessage());
        }
    }
}
