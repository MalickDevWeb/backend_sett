package malick.devweb.sett_back;

import malick.devweb.sett_back.controller.ControleurAuthentification;
import malick.devweb.sett_back.dto.reponses.ReponseAuthentification;
import malick.devweb.sett_back.dto.requetes.RequeteAuthentification;
import malick.devweb.sett_back.dto.requetes.RequeteInitAuthentification;
import malick.devweb.sett_back.entity.Client;
import malick.devweb.sett_back.entity.RoleUtilisateur;
import malick.devweb.sett_back.entity.enums.RoleUtilisateurEnum;
import malick.devweb.sett_back.repository.RoleUtilisateurRepository;
import malick.devweb.sett_back.repository.UtilisateurRepository;
import malick.devweb.sett_back.security.JwtUtil;
import malick.devweb.sett_back.service.ServiceOTP;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.ResponseEntity;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@ActiveProfiles("test")
@Transactional
public class AuthentificationTest {

  @Autowired
  private ControleurAuthentification controleurAuth;

  @Autowired
  private ServiceOTP serviceOTP;

  @Autowired
  private UtilisateurRepository utilisateurRepository;

  @Autowired
  private RoleUtilisateurRepository roleRepository;

  @Autowired
  private JwtUtil jwtUtil;

  private Client utilisateurTest;
  private String emailTest = "test@example.com";
  private String numeroTelephoneTest = "+221771234567";

  @BeforeEach
  void setUp() {
    // Créer un rôle de test
    RoleUtilisateur roleClient = roleRepository.findByRole(RoleUtilisateurEnum.CLIENT)
        .orElseGet(() -> {
          RoleUtilisateur role = new RoleUtilisateur(RoleUtilisateurEnum.CLIENT);
          return roleRepository.save(role);
        });

    // Créer un utilisateur de test
    utilisateurTest = new Client("Test User", emailTest, numeroTelephoneTest);
    utilisateurTest.getRoles().add(roleClient);
    utilisateurRepository.save(utilisateurTest);
  }

  @Test
  void testDemarrerAuthentification() {
    // Tester le démarrage d'authentification
    RequeteInitAuthentification requete = new RequeteInitAuthentification();
    requete.setIdentifiant(emailTest);

    ResponseEntity<String> response = controleurAuth.demarrerAuthentification(requete);

    assertThat(response.getStatusCode().is2xxSuccessful()).isTrue();
    assertThat(response.getBody()).contains("OTP envoyé");
  }

  @Test
  void testGenererOTP() {
    // Tester la génération d'OTP
    String otp = serviceOTP.envoyerOTP(numeroTelephoneTest, "AUTHENTIFICATION");

    assertThat(otp).isNotNull();
    assertThat(otp.length()).isEqualTo(6);
    assertThat(otp).matches("\\d{6}");
  }

  @Test
  void testVerifierOTP() {
    // Générer un OTP
    String otpCode = serviceOTP.envoyerOTP(numeroTelephoneTest, "AUTHENTIFICATION");

    // Vérifier l'OTP
    boolean isValid = serviceOTP.verifierOTP(numeroTelephoneTest, otpCode);

    assertThat(isValid).isTrue();
  }

  @Test
  void testAuthentificationComplete() throws Exception {
    // Étape 1: Démarrer l'authentification
    RequeteInitAuthentification requeteOTP = new RequeteInitAuthentification();
    requeteOTP.setIdentifiant(emailTest);
    ResponseEntity<String> otpResponse = controleurAuth.demarrerAuthentification(requeteOTP);
    assertThat(otpResponse.getStatusCode().is2xxSuccessful()).isTrue();

    // Étape 2: Récupérer le code OTP (en développement, il est affiché dans les
    // logs)
    // Pour le test, nous générons directement un OTP valide
    String otpCode = serviceOTP.envoyerOTP(numeroTelephoneTest, "AUTHENTIFICATION");

    // Étape 3: Tenter l'authentification
    RequeteAuthentification requete = new RequeteAuthentification();
    requete.setIdentifiant(emailTest);
    requete.setCodeOtp(otpCode);

    ResponseEntity<ReponseAuthentification> authResponse = controleurAuth.authentifier(requete);

    // Vérifications
    assertThat(authResponse.getStatusCode().is2xxSuccessful()).isTrue();
    ReponseAuthentification reponse = authResponse.getBody();
    assertThat(reponse).isNotNull();
    assertThat(reponse.getToken()).isNotNull();
    assertThat(reponse.getRefreshToken()).isNotNull();
    assertThat(reponse.getEmail()).isEqualTo(emailTest);
    assertThat(reponse.getRoles()).isNotEmpty();
  }

  @Test
  void testJwtTokenGeneration() {
    // Tester la génération de tokens JWT
    String token = jwtUtil.generateTokenFromUsername(emailTest);

    assertThat(token).isNotNull();
    assertThat(jwtUtil.getUsernameFromToken(token)).isEqualTo(emailTest);
    assertThat(jwtUtil.validateToken(token)).isTrue();
  }

  @Test
  void testRoleUtilisateurCreation() {
    // Vérifier que les rôles sont créés
    RoleUtilisateur roleClient = roleRepository.findByRole(RoleUtilisateurEnum.CLIENT).orElse(null);
    assertThat(roleClient).isNotNull();
    assertThat(roleClient.getRole()).isEqualTo(RoleUtilisateurEnum.CLIENT);
  }
}
