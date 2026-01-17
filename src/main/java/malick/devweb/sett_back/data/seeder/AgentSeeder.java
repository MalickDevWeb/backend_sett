package malick.devweb.sett_back.data.seeder;

import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

import malick.devweb.sett_back.data.factory.AgentFactory;
import malick.devweb.sett_back.entity.Agent;
import malick.devweb.sett_back.repository.AgentRepository;

@Component
@ConditionalOnProperty(value = "app.seeding.enabled", havingValue = "true", matchIfMissing = true)
public class AgentSeeder implements CommandLineRunner {

  private final AgentRepository agentRepository;

  public AgentSeeder(AgentRepository agentRepository) {
    this.agentRepository = agentRepository;
  }

  @Override
  public void run(String... args) throws Exception {
    int count = 0;

    while (count < 10) {
      Agent agent = AgentFactory.creerAgentAleatoire();

      boolean emailExiste = agentRepository.existsByEmail(agent.getEmail());
      boolean telExiste = agentRepository.existsByNumeroTelephone(agent.getNumeroTelephone());

      if (!emailExiste && !telExiste) {
        agentRepository.save(agent);
        count++;
      } else {
        System.out.println("⚠️ Agent déjà existant : " + agent.getEmail() + " / " + agent.getNumeroTelephone());
      }
    }

    System.out.println("✅ 10 agents uniques insérés dans la base !");
  }
}
