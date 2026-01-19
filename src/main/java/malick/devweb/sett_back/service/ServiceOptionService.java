package malick.devweb.sett_back.service;

import malick.devweb.sett_back.dto.reponses.ReponseOptionService;
import malick.devweb.sett_back.dto.requetes.RequeteCreationOptionService;
import malick.devweb.sett_back.dto.requetes.RequeteUpdateOptionService;
import malick.devweb.sett_back.entity.OptionService;
import malick.devweb.sett_back.repository.RepositoryOptionService;
import malick.devweb.sett_back.repository.RepositoryService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@Transactional
public class ServiceOptionService {

  @Autowired
  private RepositoryOptionService repositoryOptionService;

  @Autowired
  private RepositoryService repositoryService;

  // ============================
  // Méthodes CRUD
  // ============================

  public List<ReponseOptionService> getOptionsByService(Long serviceId) {
    List<OptionService> options = repositoryOptionService.findActiveByServiceId(serviceId);
    return options.stream()
        .map(this::convertToResponse)
        .collect(Collectors.toList());
  }

  public ReponseOptionService getOptionById(Long id) {
    OptionService option = repositoryOptionService.findById(id)
        .orElseThrow(() -> new RuntimeException("Option de service non trouvée: " + id));
    return convertToResponse(option);
  }

  public ReponseOptionService createOption(Long serviceId, RequeteCreationOptionService request) {
    // Vérifier que le service existe
    malick.devweb.sett_back.entity.Service serviceEntity = repositoryService.findById(serviceId)
        .orElseThrow(() -> new RuntimeException("Service non trouvé: " + serviceId));

    // Vérifier que l'identifiant est unique pour ce service
    if (repositoryOptionService.existsByIdentifiantAndServiceId(request.getIdentifiant(), serviceId)) {
      throw new RuntimeException("Une option avec cet identifiant existe déjà pour ce service");
    }

    OptionService option = new OptionService();
    option.setIdentifiant(request.getIdentifiant());
    option.setNom(request.getNom());
    option.setDescription(request.getDescription());
    option.setPrix(request.getPrix());
    option.setDureeAjoutMinutes(request.getDureeAjoutMinutes());
    option.setOrdreAffichage(request.getOrdreAffichage());
    option.setIcone(request.getIcone());
    option.setService(serviceEntity);

    OptionService saved = repositoryOptionService.save(option);
    return convertToResponse(saved);
  }

  public ReponseOptionService updateOption(Long id, RequeteUpdateOptionService request) {
    OptionService option = repositoryOptionService.findById(id)
        .orElseThrow(() -> new RuntimeException("Option de service non trouvée: " + id));

    // Vérifier que l'identifiant est unique pour ce service (si changé)
    if (!option.getIdentifiant().equals(request.getIdentifiant()) &&
        repositoryOptionService.existsByIdentifiantAndServiceId(request.getIdentifiant(),
            option.getService().getId())) {
      throw new RuntimeException("Une option avec cet identifiant existe déjà pour ce service");
    }

    option.setIdentifiant(request.getIdentifiant());
    option.setNom(request.getNom());
    option.setDescription(request.getDescription());
    if (request.getPrix() != null)
      option.setPrix(request.getPrix());
    if (request.getDureeAjoutMinutes() != null)
      option.setDureeAjoutMinutes(request.getDureeAjoutMinutes());
    if (request.getOrdreAffichage() != null)
      option.setOrdreAffichage(request.getOrdreAffichage());
    option.setIcone(request.getIcone());

    OptionService saved = repositoryOptionService.save(option);
    return convertToResponse(saved);
  }

  public void deleteOption(Long id) {
    if (!repositoryOptionService.existsById(id)) {
      throw new RuntimeException("Option de service non trouvée: " + id);
    }
    repositoryOptionService.deleteById(id);
  }

  public ReponseOptionService toggleActive(Long id) {
    OptionService option = repositoryOptionService.findById(id)
        .orElseThrow(() -> new RuntimeException("Option de service non trouvée: " + id));

    if (option.getEstActif()) {
      option.desactiver();
    } else {
      option.activer();
    }

    OptionService saved = repositoryOptionService.save(option);
    return convertToResponse(saved);
  }

  // ============================
  // Méthodes utilitaires
  // ============================

  private ReponseOptionService convertToResponse(OptionService option) {
    ReponseOptionService response = new ReponseOptionService();
    response.setId(option.getId());
    response.setIdentifiant(option.getIdentifiant());
    response.setNom(option.getNom());
    response.setDescription(option.getDescription());
    response.setPrix(option.getPrix());
    response.setDureeAjoutMinutes(option.getDureeAjoutMinutes());
    response.setEstActif(option.getEstActif());
    response.setOrdreAffichage(option.getOrdreAffichage());
    response.setIcone(option.getIcone());
    response.setServiceId(option.getService().getId());
    response.setServiceNom(option.getService().getTitre());
    response.setDateCreation(option.getDateCreation());
    response.setDateModification(option.getDateModification());
    return response;
  }
}
