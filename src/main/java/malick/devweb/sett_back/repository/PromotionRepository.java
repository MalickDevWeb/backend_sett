package malick.devweb.sett_back.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import malick.devweb.sett_back.entity.Promotion;

import java.util.Optional;

@Repository
public interface PromotionRepository extends JpaRepository<Promotion, Long> {

  Page<Promotion> findByEstActifTrue(Pageable pageable);

  Optional<Promotion> findByCodePromoAndEstActifTrue(String codePromo);

  boolean existsByCodePromo(String codePromo);

  @Query("SELECT p FROM Promotion p WHERE p.estActif = true AND p.dateDebut <= :now AND (p.dateFin IS NULL OR p.dateFin >= :now)")
  Page<Promotion> findActivePromotions(@Param("now") java.time.LocalDateTime now, Pageable pageable);
}
