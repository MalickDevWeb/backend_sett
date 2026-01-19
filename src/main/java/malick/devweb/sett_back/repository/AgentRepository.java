package malick.devweb.sett_back.repository;

import malick.devweb.sett_back.core.enums.StatutAgent;
import malick.devweb.sett_back.entity.Agent;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface AgentRepository extends JpaRepository<Agent, UUID> {

    Optional<Agent> findByEmail(String email);

    Optional<Agent> findByNumeroTelephone(String numeroTelephone);

    boolean existsByEmail(String email);

    boolean existsByNumeroTelephone(String numeroTelephone);

    List<Agent> findByStatut(StatutAgent statut);

    List<Agent> findByZoneInterventionContaining(String zone);

    List<Agent> findBySpecialitesContaining(String specialite);

    @Query("SELECT a FROM Agent a WHERE a.actif = true AND a.statut = :statut")
    List<Agent> findAgentsActifsByStatut(@Param("statut") StatutAgent statut);

    @Query("SELECT a FROM Agent a WHERE a.actif = true AND a.statut = 'ACTIF' AND a.zoneIntervention LIKE %:zone%")
    List<Agent> findAgentsDisponiblesParZone(@Param("zone") String zone);

    @Query("SELECT a FROM Agent a WHERE a.actif = true ORDER BY a.noteMoyenne DESC, a.nombreServicesRealises DESC")
    List<Agent> findTopAgentsByNote();

    @Query("SELECT COUNT(a) FROM Agent a WHERE a.actif = true AND a.statut = 'ACTIF'")
    Long countAgentsActifs();

    @Query("SELECT AVG(a.noteMoyenne) FROM Agent a WHERE a.actif = true AND a.noteMoyenne IS NOT NULL")
    Double getNoteMoyenneGlobale();
}
