package malick.devweb.sett_back.entity;

import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import malick.devweb.sett_back.entity.enums.RoleUtilisateurEnum;

@Entity
@Table(name = "role_utilisateurs")
@Data
@NoArgsConstructor
public class RoleUtilisateur {

  @Id
  @GeneratedValue
  @Column(name = "id", updatable = false, nullable = false, columnDefinition = "uuid")
  private UUID id;

  @Column(name = "role_utilisateur", nullable = false, length = 50)
  @Enumerated(EnumType.STRING)
  private RoleUtilisateurEnum role;

  @ManyToMany(fetch = FetchType.EAGER)
  @JoinTable(name = "role_permission", joinColumns = @JoinColumn(name = "role_id"), inverseJoinColumns = @JoinColumn(name = "permission_id"))
  private Set<Permission> permissions = new HashSet<>();

  public RoleUtilisateur(RoleUtilisateurEnum role) {
    this.role = role;
  }

}
