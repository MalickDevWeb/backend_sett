package malick.devweb.sett_back.data.seeder;

import malick.devweb.sett_back.entity.Permission;
import malick.devweb.sett_back.entity.RoleUtilisateur;
import malick.devweb.sett_back.entity.enums.PermissionType;
import malick.devweb.sett_back.entity.enums.RoleUtilisateurEnum;
import malick.devweb.sett_back.repository.PermissionRepository;
import malick.devweb.sett_back.repository.RoleUtilisateurRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import java.util.Arrays;
import java.util.HashSet;
import java.util.Optional;
import java.util.Set;

@Component
@Order(1) // Exécuter en premier
@ConditionalOnProperty(value = "app.seeding.enabled", havingValue = "true", matchIfMissing = true)
public class RoleSeeder implements CommandLineRunner {

  @Autowired
  private RoleUtilisateurRepository roleRepository;

  @Autowired
  private PermissionRepository permissionRepository;

  @Override
  public void run(String... args) throws Exception {
    System.out.println("🌱 Initialisation des rôles et permissions...");

    // Créer les permissions de base
    creerPermissions();

    // Créer les rôles avec leurs permissions
    creerRoles();

    System.out.println("✅ Rôles et permissions initialisés avec succès!");
  }

  private void creerPermissions() {
    Arrays.stream(PermissionType.values()).forEach(permissionType -> {
      Optional<Permission> existing = permissionRepository.findByNomPermission(permissionType);
      if (!existing.isPresent()) {
        Permission permission = new Permission();
        permission.setNomPermission(permissionType);
        permission.setDescriptionPermission(getDescriptionForPermission(permissionType));
        permissionRepository.save(permission);
        System.out.println("   📝 Permission créée: " + permissionType);
      }
    });
  }

  private void creerRoles() {
    // Rôle ADMIN
    creerRole(RoleUtilisateurEnum.ADMIN, Arrays.asList(
        PermissionType.CREER_UTILISATEUR,
        PermissionType.MODIFIER_UTILISATEUR,
        PermissionType.SUPPRIMER_UTILISATEUR,
        PermissionType.VOIR_STATISTIQUES,
        PermissionType.GERER_STOCK));

    // Rôle CLIENT
    creerRole(RoleUtilisateurEnum.CLIENT, Arrays.asList(
    // Permissions limitées pour les clients
    ));

    // Rôle AGENT
    creerRole(RoleUtilisateurEnum.AGENT, Arrays.asList(
        PermissionType.VOIR_STATISTIQUES));
  }

  private void creerRole(RoleUtilisateurEnum roleEnum, java.util.List<PermissionType> permissionTypes) {
    Optional<RoleUtilisateur> existingRole = roleRepository.findByRole(roleEnum);
    if (!existingRole.isPresent()) {
      RoleUtilisateur role = new RoleUtilisateur(roleEnum);

      Set<Permission> permissions = new HashSet<>();
      for (PermissionType permissionType : permissionTypes) {
        Optional<Permission> permission = permissionRepository.findByNomPermission(permissionType);
        permission.ifPresent(permissions::add);
      }

      role.setPermissions(permissions);
      roleRepository.save(role);
      System.out.println("   👤 Rôle créé: " + roleEnum + " avec " + permissions.size() + " permissions");
    }
  }

  private String getDescriptionForPermission(PermissionType permissionType) {
    switch (permissionType) {
      case CREER_UTILISATEUR:
        return "Permet de créer de nouveaux utilisateurs";
      case MODIFIER_UTILISATEUR:
        return "Permet de modifier les informations des utilisateurs";
      case SUPPRIMER_UTILISATEUR:
        return "Permet de supprimer des utilisateurs";
      case VOIR_STATISTIQUES:
        return "Permet de consulter les statistiques et rapports";
      case GERER_STOCK:
        return "Permet de gérer l'inventaire et les stocks";
      default:
        return "Permission " + permissionType.name();
    }
  }
}
