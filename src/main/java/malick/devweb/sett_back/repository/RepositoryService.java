package malick.devweb.sett_back.repository;

import malick.devweb.sett_back.entity.Service;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface RepositoryService extends JpaRepository<Service, Long> {

    List<Service> findByEstActifTrue();

    List<Service> findByCategorie(String categorie);

    List<Service> findByEstPopulaireTrue();

    Optional<Service> findByTitre(String titre);

    @Query("SELECT s FROM Service s WHERE s.estActif = true ORDER BY s.ordreAffichage ASC, s.titre ASC")
    List<Service> findActiveOrdered();

    @Query("SELECT s FROM Service s WHERE LOWER(s.titre) LIKE LOWER(CONCAT('%', :keyword, '%')) OR LOWER(s.description) LIKE LOWER(CONCAT('%', :keyword, '%'))")
    List<Service> searchByKeyword(@Param("keyword") String keyword);
}
