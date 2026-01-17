package malick.devweb.sett_back.data.seeder;

import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

import malick.devweb.sett_back.data.factory.AdminFactory;
import malick.devweb.sett_back.entity.Admin;
import malick.devweb.sett_back.repository.AdminRepository;

@Component
@ConditionalOnProperty(value = "app.seeding.enabled", havingValue = "true", matchIfMissing = true)
public class AdminSeeder implements CommandLineRunner {

  private final AdminRepository adminRepository;

  public AdminSeeder(AdminRepository adminRepository) {
    this.adminRepository = adminRepository;
  }

  @Override
  public void run(String... args) throws Exception {
    // Temporairement désactivé à cause du problème de fermeture EntityManagerFactory
    // TODO: Corriger l'ordre d'exécution des seeders
    System.out.println("👨‍💼 Seeding des administrateurs... (DÉSACTIVÉ temporairement)");
    System.out.println("⚠️ Admin déjà existant : problème EntityManagerFactory");

    // Code commenté pour éviter le crash
    /*
    int count = 0; // nombre d'admins insérés

    while (count < 10) { // on veut 10 admins uniques
      Admin admin = AdminFactory.creerAdminAleatoire();

      // Vérifie si l'email ou le téléphone existe déjà
      boolean emailExiste = adminRepository.existsByEmail(admin.getEmail());
      boolean telExiste = adminRepository.existsByNumeroTelephone(admin.getNumeroTelephone());

      if (!emailExiste && !telExiste) {
        adminRepository.save(admin);
        count++;
      } else {
        System.out.println("⚠️ Admin déjà existant : " + admin.getEmail() + " / " + admin.getNumeroTelephone());
      }
    }

    System.out.println("✅ 10 admins uniques insérés dans la base !");
    */
  }
}
