package malick.devweb.sett_back.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import malick.devweb.sett_back.entity.Paiement;
import malick.devweb.sett_back.entity.enums.StatusPaiementEnum;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface PaiementRepository extends JpaRepository<Paiement, UUID> {

    Optional<Paiement> findByReferencePaiement(String referencePaiement);

    Optional<Paiement> findByReferenceTransaction(String referenceTransaction);

    Page<Paiement> findByClientId(UUID clientId, Pageable pageable);

    Page<Paiement> findByAgentId(UUID agentId, Pageable pageable);

    List<Paiement> findByStatutAndDateCreationBefore(StatusPaiementEnum statut, LocalDateTime dateCreation);

    @Query("SELECT p FROM Paiement p WHERE p.statut = :statut AND p.dateCreation < :dateExpiration")
    List<Paiement> findExpiredPayments(@Param("statut") StatusPaiementEnum statut,
                                     @Param("dateExpiration") LocalDateTime dateExpiration);

    @Query("SELECT SUM(p.montant) FROM Paiement p WHERE p.statut = 'REUSSI' AND p.dateConfirmation BETWEEN :debut AND :fin")
    BigDecimal calculateTotalRevenue(@Param("debut") LocalDateTime debut, @Param("fin") LocalDateTime fin);

    @Query("SELECT COUNT(p) FROM Paiement p WHERE p.statut = 'REUSSI' AND p.dateConfirmation BETWEEN :debut AND :fin")
    Long countSuccessfulPayments(@Param("debut") LocalDateTime debut, @Param("fin") LocalDateTime fin);

    @Query("SELECT p.methodePaiement, COUNT(p) FROM Paiement p WHERE p.statut = 'REUSSI' AND p.dateConfirmation BETWEEN :debut AND :fin GROUP BY p.methodePaiement")
    List<Object[]> countPaymentsByMethod(@Param("debut") LocalDateTime debut, @Param("fin") LocalDateTime fin);

    @Query("SELECT p FROM Paiement p WHERE p.statut IN ('EN_ATTENTE', 'INITIE') ORDER BY p.dateCreation ASC")
    List<Paiement> findPendingPayments();

    @Query("SELECT p FROM Paiement p WHERE p.statut = 'REUSSI' AND p.estCommissionPayee = false AND p.dateConfirmation < :dateLimite")
    List<Paiement> findUnpaidCommissions(@Param("dateLimite") LocalDateTime dateLimite);
}
