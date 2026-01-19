package malick.devweb.sett_back.repository;

import malick.devweb.sett_back.entity.LocaliteSenegal;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface LocaliteSenegalRepository extends JpaRepository<LocaliteSenegal, Long> {

    // Recherche par ville
    List<LocaliteSenegal> findByVilleIgnoreCase(String ville);

    // Recherche par ville et quartier
    List<LocaliteSenegal> findByVilleIgnoreCaseAndQuartierIgnoreCase(String ville, String quartier);

    // Recherche par quartier dans une ville
    @Query("SELECT l FROM LocaliteSenegal l WHERE LOWER(l.ville) = LOWER(:ville) AND LOWER(l.quartier) LIKE LOWER(CONCAT('%', :quartier, '%'))")
    List<LocaliteSenegal> findQuartiersInVille(@Param("ville") String ville, @Param("quartier") String quartier);

    // Recherche par région
    List<LocaliteSenegal> findByRegionIgnoreCase(String region);

    // Recherche par coordonnées (dans un rayon)
    @Query("SELECT l FROM LocaliteSenegal l WHERE " +
           "SQRT(POWER(l.latitude - :lat, 2) + POWER(l.longitude - :lon, 2)) < :radius")
    List<LocaliteSenegal> findNearCoordinates(@Param("lat") Double lat, @Param("lon") Double lon, @Param("radius") Double radius);

    // Recherche par OSM ID
    Optional<LocaliteSenegal> findByOsmId(String osmId);

    // Vérifier si une combinaison ville/quartier existe
    boolean existsByVilleIgnoreCaseAndQuartierIgnoreCase(String ville, String quartier);

    // Vérifier si une ville existe
    boolean existsByVilleIgnoreCase(String ville);
}
