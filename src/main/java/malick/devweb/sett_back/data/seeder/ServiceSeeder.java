package malick.devweb.sett_back.data.seeder;

import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

import malick.devweb.sett_back.data.factory.OptionServiceFactory;
import malick.devweb.sett_back.data.factory.ServiceFactory;
import malick.devweb.sett_back.entity.OptionService;
import malick.devweb.sett_back.entity.Service;
import malick.devweb.sett_back.repository.ServiceRepository;

@Component
@ConditionalOnProperty(value = "app.seeding.enabled", havingValue = "true", matchIfMissing = true)
public class ServiceSeeder implements CommandLineRunner {

  private final ServiceRepository serviceRepository;

  public ServiceSeeder(ServiceRepository serviceRepository) {
    this.serviceRepository = serviceRepository;
  }

  @Override
  public void run(String... args) throws Exception {
    if (serviceRepository.count() > 0) {
      System.out.println("⚠️ Services déjà existants, aucun ajout effectué.");
      return;
    }

    int nombreServices = 20; // Créer 20 services

    for (int i = 0; i < nombreServices; i++) {
      Service service = ServiceFactory.creerServiceAleatoire();

      // Ajouter 1 à 4 options par service
      int nombreOptions = 1 + (int) (Math.random() * 4);
      for (int j = 0; j < nombreOptions; j++) {
        OptionService option = OptionServiceFactory.creerOptionServiceAleatoire(service);
        service.ajouterOption(option);
      }

      serviceRepository.save(service);
      System.out
          .println("✅ Service créé : " + service.getTitre() + " avec " + service.getOptions().size() + " options");
    }

    System.out.println("✅ " + nombreServices + " services avec leurs options créés !");
  }
}
