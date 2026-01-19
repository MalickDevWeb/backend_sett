package malick.devweb.sett_back.repository;

import malick.devweb.sett_back.entity.Agent;
import malick.devweb.sett_back.core.enums.StatutAgent;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface RepositoryAgent extends JpaRepository<Agent, UUID> {

  Page<Agent> findByStatut(StatutAgent statut, Pageable pageable);

  Page<Agent> findAll(Pageable pageable);

  Optional<Agent> findByNumeroTelephone(String numeroTelephone);

  boolean existsByNumeroTelephone(String numeroTelephone);

  @Query("SELECT a FROM Agent a WHERE a.actif = true ORDER BY a.nomComplet ASC")
  List<Agent> findActiveAgents();

  @Query("SELECT a FROM Agent a WHERE a.latitude IS NOT NULL AND a.longitude IS NOT NULL")
  List<Agent> findAgentsWithLocation();
}
