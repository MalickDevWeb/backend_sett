package malick.devweb.sett_back.evens;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Événement déclenché lorsqu'un OTP doit être envoyé
 * Utilisé pour l'inscription/connexion automatique de clients
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class EvenementOtpEnvoye {

  private String destinataire; // Email ou numéro de téléphone
  private String codeOtp;
  private String typeOtp; // "INSCRIPTION" ou "CONNEXION"
  private boolean isEmail; // true si destinataire est un email, false si téléphone

  public EvenementOtpEnvoye(String destinataire, String codeOtp, String typeOtp) {
    this.destinataire = destinataire;
    this.codeOtp = codeOtp;
    this.typeOtp = typeOtp;
    this.isEmail = destinataire.contains("@");
  }
}
