package malick.devweb.sett_back.repository;

import malick.devweb.sett_back.core.abstractClasse.UtilisateurAbstrait;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface UtilisateurRepository extends JpaRepository<UtilisateurAbstrait, UUID> {
  Optional<UtilisateurAbstrait> findByEmail(String email);

  Optional<UtilisateurAbstrait> findByNumeroTelephone(String numeroTelephone);

  boolean existsByEmail(String email);

  boolean existsByNumeroTelephone(String numeroTelephone);
}
