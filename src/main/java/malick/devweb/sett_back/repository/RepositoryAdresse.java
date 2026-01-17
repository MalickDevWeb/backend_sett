package malick.devweb.sett_back.repository;

import malick.devweb.sett_back.entity.Adresse;
import malick.devweb.sett_back.entity.Client;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface RepositoryAdresse extends JpaRepository<Adresse, Long> {

    List<Adresse> findByClient(Client client);

    List<Adresse> findByClientId(UUID clientId);

    Optional<Adresse> findByIdAndClientId(Long id, UUID clientId);

    boolean existsByClientIdAndEstPrincipaleTrue(UUID clientId);

    @Query("SELECT a FROM Adresse a WHERE a.client.id = :clientId AND a.estPrincipale = true")
    Optional<Adresse> findAdressePrincipaleByClientId(@Param("clientId") UUID clientId);

    @Modifying
    @Query("UPDATE Adresse a SET a.estPrincipale = false WHERE a.client.id = :clientId AND a.id != :adresseId")
    void resetAutresAdressesPrincipales(@Param("clientId") UUID clientId, @Param("adresseId") Long adresseId);
}
