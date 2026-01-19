package malick.devweb.sett_back.service;

import malick.devweb.sett_back.dto.reponses.ReponseAgent;
import malick.devweb.sett_back.dto.requetes.RequeteCreationAgent;
import malick.devweb.sett_back.dto.requetes.RequeteModificationAgent;
import malick.devweb.sett_back.entity.Agent;
import malick.devweb.sett_back.core.enums.StatutAgent;
import malick.devweb.sett_back.repository.AgentRepository;
import malick.devweb.sett_back.repository.RepositoryAgent;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@Transactional
public class ServiceAgent {

  @Autowired
  private RepositoryAgent repositoryAgent;

  @Autowired
  private AgentRepository agentRepository;

  // ============================
  // Méthodes CRUD
  // ============================

  public Page<ReponseAgent> getAllAgents(Pageable pageable, String statut) {
    Page<Agent> agents;
    if (statut != null && !statut.isEmpty()) {
      try {
        StatutAgent statutEnum = StatutAgent.valueOf(statut.toUpperCase());
        agents = repositoryAgent.findByStatut(statutEnum, pageable);
      } catch (IllegalArgumentException e) {
        throw new IllegalArgumentException("Statut invalide: " + statut);
      }
    } else {
      agents = repositoryAgent.findAll(pageable);
    }
    return agents.map(this::convertToResponse);
  }

  public ReponseAgent getAgentById(UUID id) {
    Agent agent = repositoryAgent.findById(id)
        .orElseThrow(() -> new RuntimeException("Agent non trouvé: " + id));
    return convertToResponse(agent);
  }

  public ReponseAgent createAgent(RequeteCreationAgent request) {
    // Vérifier que le numéro de téléphone n'existe pas déjà
    if (repositoryAgent.existsByNumeroTelephone(request.getNumeroTelephone())) {
      throw new RuntimeException("Un agent avec ce numéro de téléphone existe déjà");
    }

    Agent agent = new Agent();
    agent.setNomComplet(request.getNomComplet());
    agent.setEmail(request.getEmail());
    agent.setNumeroTelephone(request.getNumeroTelephone());
    agent.setVehicule(request.getVehicule());
    agent.setModeleVehicule(request.getModeleVehicule());
    agent.setImmatriculationVehicule(request.getImmatriculationVehicule());
    agent.setZoneIntervention(request.getZoneIntervention());
    agent.setSpecialites(request.getSpecialites());
    agent.setSalaireBase(request.getSalaireBase());
    agent.setCommissionPourcentage(request.getCommissionPourcentage());

    Agent saved = repositoryAgent.save(agent);
    return convertToResponse(saved);
  }

  public ReponseAgent updateAgent(UUID id, RequeteModificationAgent request) {
    Agent agent = repositoryAgent.findById(id)
        .orElseThrow(() -> new RuntimeException("Agent non trouvé: " + id));

    if (request.getNomComplet() != null)
      agent.setNomComplet(request.getNomComplet());
    if (request.getEmail() != null)
      agent.setEmail(request.getEmail());
    if (request.getVehicule() != null)
      agent.setVehicule(request.getVehicule());
    if (request.getModeleVehicule() != null)
      agent.setModeleVehicule(request.getModeleVehicule());
    if (request.getImmatriculationVehicule() != null)
      agent.setImmatriculationVehicule(request.getImmatriculationVehicule());
    if (request.getZoneIntervention() != null)
      agent.setZoneIntervention(request.getZoneIntervention());
    if (request.getSpecialites() != null)
      agent.setSpecialites(request.getSpecialites());
    if (request.getSalaireBase() != null)
      agent.setSalaireBase(request.getSalaireBase());
    if (request.getCommissionPourcentage() != null)
      agent.setCommissionPourcentage(request.getCommissionPourcentage());

    Agent saved = repositoryAgent.save(agent);
    return convertToResponse(saved);
  }

  public ReponseAgent updateStatus(UUID id, String statut) {
    Agent agent = repositoryAgent.findById(id)
        .orElseThrow(() -> new RuntimeException("Agent non trouvé: " + id));

    try {
      StatutAgent statutEnum = StatutAgent.valueOf(statut.toUpperCase());
      agent.setStatut(statutEnum);
    } catch (IllegalArgumentException e) {
      throw new IllegalArgumentException("Statut invalide: " + statut);
    }

    Agent saved = repositoryAgent.save(agent);
    return convertToResponse(saved);
  }

  public ReponseAgent updateLocation(UUID id, Double latitude, Double longitude) {
    Agent agent = repositoryAgent.findById(id)
        .orElseThrow(() -> new RuntimeException("Agent non trouvé: " + id));

    agent.setLatitude(BigDecimal.valueOf(latitude));
    agent.setLongitude(BigDecimal.valueOf(longitude));

    Agent saved = repositoryAgent.save(agent);
    return convertToResponse(saved);
  }

  // ============================
  // Méthodes utilitaires
  // ============================

  private ReponseAgent convertToResponse(Agent agent) {
    ReponseAgent response = new ReponseAgent();
    // Convert UUID to Long for compatibility (simplified)
    response.setId(agent.getId().getMostSignificantBits() & Long.MAX_VALUE);
    response.setNomComplet(agent.getNomComplet());
    response.setEmail(agent.getEmail());
    response.setNumeroTelephone(agent.getNumeroTelephone());
    response.setVehicule(agent.getVehicule());
    response.setModeleVehicule(agent.getModeleVehicule());
    response.setImmatriculationVehicule(agent.getImmatriculationVehicule());
    response.setZoneIntervention(agent.getZoneIntervention());
    response.setSpecialites(agent.getSpecialites());
    response.setStatut(agent.getStatut().name());
    response.setSalaireBase(agent.getSalaireBase());
    response.setCommissionPourcentage(agent.getCommissionPourcentage());
    response.setDisponibilites(agent.getDisponibilites());
    response.setDateCreation(agent.getDateCreation());
    response.setDateModification(agent.getDateModification());
    return response;
  }
}
