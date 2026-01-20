package malick.devweb.sett_back.dto.reponses;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.UUID;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ReponseAdmin {

  private UUID id;
  private String nomComplet;
  private String email;
  private String numeroTelephone;
  private Boolean estSuperAdmin;
  private Boolean peutGererAgents;
  private Boolean peutGererClients;
  private Boolean peutGererReservations;
  private Boolean peutGererPaiements;
  private Boolean peutVoirStatistiques;
  private Boolean peutConfigurerSysteme;
  private Boolean notificationsActives;
  private LocalDateTime dateCreation;
  private LocalDateTime dateDerniereActivite;
  private String derniereIpConnexion;

  // Constructeur simplifié
  public ReponseAdmin(UUID id, String nomComplet, String email, Boolean estSuperAdmin) {
    this.id = id;
    this.nomComplet = nomComplet;
    this.email = email;
    this.estSuperAdmin = estSuperAdmin;
  }
}
