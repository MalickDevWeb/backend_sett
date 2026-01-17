package malick.devweb.sett_back.data.seeder;

import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

import malick.devweb.sett_back.data.factory.PromotionFactory;
import malick.devweb.sett_back.entity.Promotion;
import malick.devweb.sett_back.repository.PromotionRepository;

@Component
@ConditionalOnProperty(value = "app.seeding.enabled", havingValue = "true", matchIfMissing = true)
public class PromotionSeeder implements CommandLineRunner {

  private final PromotionRepository promotionRepository;

  public PromotionSeeder(PromotionRepository promotionRepository) {
    this.promotionRepository = promotionRepository;
  }

  @Override
  public void run(String... args) throws Exception {
    if (promotionRepository.count() > 0) {
      System.out.println("⚠️ Promotions déjà existantes, aucun ajout effectué.");
      return;
    }

    int nombrePromotions = 10;

    for (int i = 0; i < nombrePromotions; i++) {
      Promotion promotion = PromotionFactory.creerPromotionAleatoire();
      promotionRepository.save(promotion);
    }

    System.out.println("✅ " + nombrePromotions + " promotions créées !");
  }
}
