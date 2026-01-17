package malick.devweb.sett_back.data.seeder;

import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

import malick.devweb.sett_back.data.factory.OTPFactory;
import malick.devweb.sett_back.entity.Client;
import malick.devweb.sett_back.entity.OTP;
import malick.devweb.sett_back.repository.ClientRepository;
import malick.devweb.sett_back.repository.OTPRepository;

import java.util.List;

@Component
@ConditionalOnProperty(value = "app.seeding.enabled", havingValue = "true", matchIfMissing = true)
public class OTPSeeder implements CommandLineRunner {

  private final OTPRepository otpRepository;
  private final ClientRepository clientRepository;

  public OTPSeeder(OTPRepository otpRepository, ClientRepository clientRepository) {
    this.otpRepository = otpRepository;
    this.clientRepository = clientRepository;
  }

  @Override
  public void run(String... args) throws Exception {
    if (otpRepository.count() > 0) {
      System.out.println("⚠️ OTP déjà existants, aucun ajout effectué.");
      return;
    }

    List<Client> clients = clientRepository.findAll();

    if (clients.isEmpty()) {
      System.out.println("⚠️ Pas de clients pour créer des OTP.");
      return;
    }

    int nombreOTP = 0;
    for (Client client : clients) {
      // 1-2 OTP par client
      int nbOTP = 1 + (int) (Math.random() * 2);
      for (int i = 0; i < nbOTP; i++) {
        OTP otp = OTPFactory.creerOTPAleatoire(client.getNumeroTelephone());
        otpRepository.save(otp);
        nombreOTP++;
      }
    }

    System.out.println("✅ " + nombreOTP + " OTP créés pour les clients !");
  }
}
