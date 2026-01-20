package malick.devweb.sett_back.data.seeder;

import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.core.annotation.Order;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import malick.devweb.sett_back.data.factory.AdminFactory;
import malick.devweb.sett_back.entity.Admin;
import malick.devweb.sett_back.entity.RoleUtilisateur;
import malick.devweb.sett_back.entity.enums.RoleUtilisateurEnum;
import malick.devweb.sett_back.repository.AdminRepository;
import malick.devweb.sett_back.repository.RoleUtilisateurRepository;

@Component
@Order(3) // Après RoleSeeder (qui est @Order(1))
@ConditionalOnProperty(value = "app.seeding.enabled", havingValue = "true", matchIfMissing = true)
public class AdminSeeder implements CommandLineRunner {

  private final AdminRepository adminRepository;
  private final RoleUtilisateurRepository roleRepository;
  private final PasswordEncoder passwordEncoder;

  public AdminSeeder(AdminRepository adminRepository, RoleUtilisateurRepository roleRepository,
      PasswordEncoder passwordEncoder) {
    this.adminRepository = adminRepository;
    this.roleRepository = roleRepository;
    this.passwordEncoder = passwordEncoder;
  }

  @Override
  public void run(String... args) throws Exception {
    System.out.println("👨‍💼 Seeding des administrateurs...");

    // Récupérer le rôle ADMIN
    RoleUtilisateur roleAdmin = roleRepository.findByRole(RoleUtilisateurEnum.ADMIN)
        .orElseThrow(() -> new RuntimeException("Rôle ADMIN non trouvé"));
    System.out.println("🔍 Rôle ADMIN trouvé: " + roleAdmin.getId() + " - " + roleAdmin.getRole());

    // Créer l'admin spécifique avec mot de passe hashé
    if (!adminRepository.existsByEmail("pppttt1732@gmail.com")) {
      Admin admin = new Admin("AdminSett", "pppttt1732@gmail.com", passwordEncoder.encode("PaMaT1732"));
      admin.setNumeroTelephone("+221771719013");
      admin.promouvoirSuperAdmin();
      admin.ajouterRole(roleAdmin);
      Admin savedAdmin = adminRepository.save(admin);
      System.out.println("✅ Admin créé : pppttt1732@gmail.com / +221771719013");
      System.out.println("🔍 Admin sauvegardé avec ID: " + savedAdmin.getId());
      System.out.println("🔍 Rôles de l'admin: " + savedAdmin.getRoles().size());
      for (RoleUtilisateur role : savedAdmin.getRoles()) {
        System.out.println("   - Rôle: " + role.getRole());
      }
    } else {
      System.out.println("ℹ️ Admin pppttt1732@gmail.com existe déjà");
    }

    System.out.println("✅ 1 admin créé dans la base !");
  }
}
