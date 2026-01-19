package malick.devweb.sett_back.repository;

import malick.devweb.sett_back.entity.OptionService;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface RepositoryOptionService extends JpaRepository<OptionService, Long> {

  List<OptionService> findByServiceIdAndEstActifTrue(Long serviceId);

  List<OptionService> findByServiceId(Long serviceId);

  boolean existsByIdentifiantAndServiceId(String identifiant, Long serviceId);

  @Query("SELECT o FROM OptionService o WHERE o.service.id = :serviceId AND o.estActif = true ORDER BY o.ordreAffichage ASC, o.nom ASC")
  List<OptionService> findActiveByServiceId(@Param("serviceId") Long serviceId);
}
