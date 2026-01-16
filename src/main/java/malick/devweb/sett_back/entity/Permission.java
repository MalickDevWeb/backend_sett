package malick.devweb.sett_back.entity;

import jakarta.persistence.*;
import lombok.*;
import malick.devweb.sett_back.entity.enums.PermissionType;

import java.util.UUID;


@Entity
@Table(name = "permission_utilisateur")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Permission {

  @Id
  @GeneratedValue
  @Column(name = "id", updatable = false, nullable = false, columnDefinition = "uuid")
  private UUID id;

  @Enumerated(EnumType.STRING)
  @Column(name = "nom_permission", nullable = false, unique = true, length = 50)
  private PermissionType nomPermission;

  @Column(name = "description_permission", length = 200)
  private String descriptionPermission;
}
