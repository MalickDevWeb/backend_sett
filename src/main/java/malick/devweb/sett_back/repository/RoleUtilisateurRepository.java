package malick.devweb.sett_back.repository;

import malick.devweb.sett_back.entity.RoleUtilisateur;
import malick.devweb.sett_back.entity.enums.RoleUtilisateurEnum;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface RoleUtilisateurRepository extends JpaRepository<RoleUtilisateur, UUID> {
  Optional<RoleUtilisateur> findByRole(RoleUtilisateurEnum role);
}
