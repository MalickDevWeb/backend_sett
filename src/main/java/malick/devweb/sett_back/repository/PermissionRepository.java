package malick.devweb.sett_back.repository;

import malick.devweb.sett_back.entity.Permission;
import malick.devweb.sett_back.entity.enums.PermissionType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface PermissionRepository extends JpaRepository<Permission, UUID> {
  Optional<Permission> findByNomPermission(PermissionType nomPermission);
}
