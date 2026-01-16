package malick.devweb.sett_back.data.factory;

import com.github.javafaker.Faker;

import malick.devweb.sett_back.entity.Promotion;

import java.time.LocalDateTime;

public class PromotionFactory {
  private static final Faker faker = new Faker(new java.util.Locale("fr"));

  public static Promotion creerPromotionAleatoire() {
    String titre = faker.commerce().promotionCode() + " - " + faker.commerce().productName();
    String description = faker.lorem().paragraph();

    // Réduction aléatoire
    double reductionPourcentage = faker.number().numberBetween(5, 50);
    LocalDateTime dateDebut = LocalDateTime.now().minusDays(faker.number().numberBetween(0, 30));
    LocalDateTime dateFin = dateDebut.plusDays(faker.number().numberBetween(30, 365));

    Promotion promotion = new Promotion(titre, description, reductionPourcentage, dateDebut, dateFin);

    return promotion;
  }
}
