package malick.devweb.sett_back.security;

import malick.devweb.sett_back.core.abstractClasse.UtilisateurAbstrait;
import malick.devweb.sett_back.entity.Permission;
import malick.devweb.sett_back.entity.RoleUtilisateur;
import malick.devweb.sett_back.repository.UtilisateurRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashSet;
import java.util.Optional;
import java.util.Set;

@Service
public class UserDetailsServiceImpl implements UserDetailsService {

  @Autowired
  private UtilisateurRepository utilisateurRepository;

  @Override
  @Transactional(readOnly = true)
  public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException {
    Optional<UtilisateurAbstrait> utilisateurOpt = utilisateurRepository.findByEmail(email);

    if (!utilisateurOpt.isPresent()) {
      throw new UsernameNotFoundException("Utilisateur non trouvé avec l'email: " + email);
    }

    UtilisateurAbstrait utilisateur = utilisateurOpt.get();

    // Vérifier si l'utilisateur est actif
    if (!utilisateur.getActif()) {
      throw new UsernameNotFoundException("Utilisateur désactivé: " + email);
    }

    // Collecter les autorités (rôles et permissions)
    Set<GrantedAuthority> authorities = new HashSet<>();

    // Ajouter les rôles
    for (RoleUtilisateur role : utilisateur.getRoles()) {
      authorities.add(new SimpleGrantedAuthority("ROLE_" + role.getRole().name()));

      // Ajouter les permissions du rôle
      for (Permission permission : role.getPermissions()) {
        authorities.add(new SimpleGrantedAuthority(permission.getNomPermission().name()));
      }
    }

    return User.builder()
        .username(utilisateur.getEmail())
        .password("") // Le mot de passe sera géré différemment (OTP)
        .authorities(authorities)
        .accountExpired(false)
        .accountLocked(false)
        .credentialsExpired(false)
        .disabled(!utilisateur.getActif())
        .build();
  }
}
