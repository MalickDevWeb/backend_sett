package malick.devweb.sett_back.entity;

import java.rmi.server.UID;
import java.util.HashSet;
import java.util.Set;

import jakarta.persistence.*;
import malick.devweb.sett_back.entity.enums.RoleUtilisateurEnum;

public class RoleUtilisateur {

  @Id
  @GeneratedValue(strategy = GenerationType.UUID)
  private UID id;

  @Column(name = "role_utilisateur", nullable = false, length = 50)
  @Enumerated(EnumType.STRING)
  private RoleUtilisateurEnum role;

  @ManyToMany(fetch = FetchType.EAGER)
  @JoinTable(
    name = "role_permission",
    joinColumns = @JoinColumn(name = "role_id"),
    inverseJoinColumns = @JoinColumn(name = "permission_id")
  )
  private Set<Permission> permissions = new HashSet<>();

}
