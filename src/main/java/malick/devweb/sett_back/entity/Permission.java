package malick.devweb.sett_back.entity;
import jakarta.persistence.*;
import lombok.*;

import malick.devweb.sett_back.entity.enums.PermissionEnum;

@Entity
@Table(name = "permission_utilisateur")
@Data
@NoArgsConstructor
@AllArgsConstructor

public class Permission {
  @Id
  @GeneratedValue(strategy = GenerationType.UUID)
  private Long id;

  @Enumerated(EnumType.STRING)
  @Column(name = "nom_permission", nullable = false, unique = true ,length = 30)
  private PermissionEnum nomPermission;

  @Column(name = "description_permission" ,nullable = true, length = 200)
  private String descriptionPermission;

}
