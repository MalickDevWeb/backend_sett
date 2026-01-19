package malick.devweb.sett_back.repository;

import malick.devweb.sett_back.entity.Reservation;
import malick.devweb.sett_back.entity.enums.StatusServiceEnum;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.UUID;

@Repository
public interface RepositoryReservation extends JpaRepository<Reservation, UUID> {

    // Recherche par statut
    Page<Reservation> findByStatut(StatusServiceEnum statut, Pageable pageable);

    // Recherche par client
    Page<Reservation> findByClientId(Long clientId, Pageable pageable);

    // Recherche par client et statut
    Page<Reservation> findByClientIdAndStatut(Long clientId, StatusServiceEnum statut, Pageable pageable);

    // Recherche par agent
    Page<Reservation> findByAgentId(Long agentId, Pageable pageable);

    // Recherche par agent et statut
    Page<Reservation> findByAgentIdAndStatut(Long agentId, StatusServiceEnum statut, Pageable pageable);

    // Recherche par statut et client
    Page<Reservation> findByStatutAndClientId(StatusServiceEnum statut, Long clientId, Pageable pageable);

    // Recherche par plage de dates
    Page<Reservation> findByDatePlanifieeBetween(LocalDateTime debut, LocalDateTime fin, Pageable pageable);

    // Recherche par numéro de réservation
    Reservation findByNumeroReservation(String numeroReservation);

    // Compter par statut
    @Query("SELECT COUNT(r) FROM Reservation r WHERE r.statut = :statut")
    long countByStatut(@Param("statut") StatusServiceEnum statut);

    // Compter par client
    @Query("SELECT COUNT(r) FROM Reservation r WHERE r.client.id = :clientId")
    long countByClientId(@Param("clientId") Long clientId);

    // Compter par agent
    @Query("SELECT COUNT(r) FROM Reservation r WHERE r.agent.id = :agentId")
    long countByAgentId(@Param("agentId") Long agentId);
}
