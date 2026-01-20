package malick.devweb.sett_back.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import malick.devweb.sett_back.dto.reponses.ReponseAdmin;
import malick.devweb.sett_back.dto.requetes.RequeteCreationAdmin;
import malick.devweb.sett_back.entity.Admin;
import malick.devweb.sett_back.exception.ExceptionMetier;
import malick.devweb.sett_back.exception.ExceptionRessourceNonTrouvee;
import malick.devweb.sett_back.repository.AdminRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class ServiceAdmin {

  private final AdminRepository adminRepository;
  private final PasswordEncoder passwordEncoder;

  /**
   * Récupère tous les administrateurs avec pagination
   */
  public Page<ReponseAdmin> getAllAdmins(Pageable pageable, String searchTerm) {
    Page<Admin> admins;

    if (searchTerm != null && !searchTerm.trim().isEmpty()) {
      // TODO: Implémenter recherche par nom/email
      admins = adminRepository.findAll(pageable);
    } else {
      admins = adminRepository.findAll(pageable);
    }

    return admins.map(this::convertToReponse);
  }

  /**
   * Récupère un administrateur par ID
   */
  public ReponseAdmin getAdminById(UUID id) {
    // Convertir UUID en Long pour le repository
    Long longId = id.getMostSignificantBits() & Long.MAX_VALUE; // Simplification pour démo
    Admin admin = adminRepository.findById(longId)
        .orElseThrow(() -> new ExceptionRessourceNonTrouvee("Administrateur non trouvé"));

    return convertToReponse(admin);
  }

  /**
   * Crée un nouvel administrateur
   */
  @Transactional
  public ReponseAdmin createAdmin(RequeteCreationAdmin request) {
    log.info("Création d'un nouvel administrateur: {}", request.getEmail());

    // Vérifier si l'email existe déjà
    if (adminRepository.existsByEmail(request.getEmail())) {
      throw new ExceptionMetier("Un administrateur avec cet email existe déjà");
    }

    // Vérifier si le téléphone existe déjà
    if (adminRepository.existsByNumeroTelephone(request.getNumeroTelephone())) {
      throw new ExceptionMetier("Un administrateur avec ce numéro existe déjà");
    }

    Admin admin = new Admin();
    admin.setNomComplet(request.getNomComplet());
    admin.setEmail(request.getEmail());
    admin.setNumeroTelephone(request.getNumeroTelephone());
    admin.setMotDePasse(passwordEncoder.encode(request.getMotDePasse()));

    // Permissions
    admin.setEstSuperAdmin(request.getEstSuperAdmin() != null ? request.getEstSuperAdmin() : false);
    admin.setPeutGererAgents(request.getPeutGererAgents() != null ? request.getPeutGererAgents() : true);
    admin.setPeutGererClients(request.getPeutGererClients() != null ? request.getPeutGererClients() : true);
    admin.setPeutGererReservations(
        request.getPeutGererReservations() != null ? request.getPeutGererReservations() : true);
    admin.setPeutGererPaiements(request.getPeutGererPaiements() != null ? request.getPeutGererPaiements() : true);
    admin.setPeutVoirStatistiques(request.getPeutVoirStatistiques() != null ? request.getPeutVoirStatistiques() : true);
    admin.setPeutConfigurerSysteme(
        request.getPeutConfigurerSysteme() != null ? request.getPeutConfigurerSysteme() : false);

    Admin savedAdmin = adminRepository.save(admin);
    log.info("Administrateur créé avec succès: {}", savedAdmin.getId());

    return convertToReponse(savedAdmin);
  }

  /**
   * Met à jour un administrateur
   */
  @Transactional
  public ReponseAdmin updateAdmin(UUID id, RequeteCreationAdmin request) {
    Long longId = id.getMostSignificantBits() & Long.MAX_VALUE;
    Admin admin = adminRepository.findById(longId)
        .orElseThrow(() -> new ExceptionRessourceNonTrouvee("Administrateur non trouvé"));

    // Mise à jour des informations de base
    if (request.getNomComplet() != null) {
      admin.setNomComplet(request.getNomComplet());
    }

    if (request.getEmail() != null && !request.getEmail().equals(admin.getEmail())) {
      if (adminRepository.existsByEmail(request.getEmail())) {
        throw new ExceptionMetier("Cet email est déjà utilisé");
      }
      admin.setEmail(request.getEmail());
    }

    if (request.getNumeroTelephone() != null && !request.getNumeroTelephone().equals(admin.getNumeroTelephone())) {
      if (adminRepository.existsByNumeroTelephone(request.getNumeroTelephone())) {
        throw new ExceptionMetier("Ce numéro de téléphone est déjà utilisé");
      }
      admin.setNumeroTelephone(request.getNumeroTelephone());
    }

    if (request.getMotDePasse() != null && !request.getMotDePasse().trim().isEmpty()) {
      admin.setMotDePasse(passwordEncoder.encode(request.getMotDePasse()));
    }

    // Mise à jour des permissions
    if (request.getEstSuperAdmin() != null) {
      admin.setEstSuperAdmin(request.getEstSuperAdmin());
    }
    if (request.getPeutGererAgents() != null) {
      admin.setPeutGererAgents(request.getPeutGererAgents());
    }
    if (request.getPeutGererClients() != null) {
      admin.setPeutGererClients(request.getPeutGererClients());
    }
    if (request.getPeutGererReservations() != null) {
      admin.setPeutGererReservations(request.getPeutGererReservations());
    }
    if (request.getPeutGererPaiements() != null) {
      admin.setPeutGererPaiements(request.getPeutGererPaiements());
    }
    if (request.getPeutVoirStatistiques() != null) {
      admin.setPeutVoirStatistiques(request.getPeutVoirStatistiques());
    }
    if (request.getPeutConfigurerSysteme() != null) {
      admin.setPeutConfigurerSysteme(request.getPeutConfigurerSysteme());
    }

    Admin updatedAdmin = adminRepository.save(admin);
    return convertToReponse(updatedAdmin);
  }

  /**
   * Supprime un administrateur
   */
  @Transactional
  public void deleteAdmin(UUID id) {
    Long longId = id.getMostSignificantBits() & Long.MAX_VALUE;
    Admin admin = adminRepository.findById(longId)
        .orElseThrow(() -> new ExceptionRessourceNonTrouvee("Administrateur non trouvé"));

    // Vérifier qu'on ne supprime pas le dernier super admin
    if (Boolean.TRUE.equals(admin.getEstSuperAdmin())) {
      long superAdminCount = adminRepository.findAll().stream()
          .filter(a -> Boolean.TRUE.equals(a.getEstSuperAdmin()))
          .count();

      if (superAdminCount <= 1) {
        throw new ExceptionMetier("Impossible de supprimer le dernier super administrateur");
      }
    }

    adminRepository.delete(admin);
    log.info("Administrateur supprimé: {}", id);
  }

  /**
   * Convertit une entité Admin en DTO de réponse
   */
  private ReponseAdmin convertToReponse(Admin admin) {
    ReponseAdmin reponse = new ReponseAdmin();
    reponse.setId(admin.getId());
    reponse.setNomComplet(admin.getNomComplet());
    reponse.setEmail(admin.getEmail());
    reponse.setNumeroTelephone(admin.getNumeroTelephone());
    reponse.setEstSuperAdmin(admin.getEstSuperAdmin());
    reponse.setPeutGererAgents(admin.getPeutGererAgents());
    reponse.setPeutGererClients(admin.getPeutGererClients());
    reponse.setPeutGererReservations(admin.getPeutGererReservations());
    reponse.setPeutGererPaiements(admin.getPeutGererPaiements());
    reponse.setPeutVoirStatistiques(admin.getPeutVoirStatistiques());
    reponse.setPeutConfigurerSysteme(admin.getPeutConfigurerSysteme());
    reponse.setNotificationsActives(admin.getNotificationsActives());
    reponse.setDateCreation(admin.getDateCreation());
    reponse.setDateDerniereActivite(admin.getDateDerniereActivite());
    reponse.setDerniereIpConnexion(admin.getDerniereIpConnexion());
    return reponse;
  }
}
