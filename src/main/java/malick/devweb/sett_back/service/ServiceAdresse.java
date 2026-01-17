package malick.devweb.sett_back.service;

import malick.devweb.sett_back.core.langues.francais.MessagesFrancais;
import malick.devweb.sett_back.dto.requetes.RequeteAjoutAdresse;
import malick.devweb.sett_back.dto.requetes.RequeteUpdateAdresse;
import malick.devweb.sett_back.entity.Adresse;
import malick.devweb.sett_back.entity.Client;
import malick.devweb.sett_back.exception.ExceptionRessourceNonTrouvee;
import malick.devweb.sett_back.repository.RepositoryAdresse;
import malick.devweb.sett_back.repository.UtilisateurRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class ServiceAdresse {

  @Autowired
  private RepositoryAdresse repositoryAdresse;

  @Autowired
  private UtilisateurRepository utilisateurRepository;

  // ============ READ ============

  public List<Adresse> getAddressesByClient(Long clientId) {
    Client client = getClientById(clientId);
    return repositoryAdresse.findByClient(client);
  }

  public Adresse getById(Long id) {
    return repositoryAdresse.findById(id)
        .orElseThrow(() -> new ExceptionRessourceNonTrouvee(String.format(MessagesFrancais.ADRESSE_NON_TROUVEE, id)));
  }

  // ============ CREATE ============

  public Adresse create(Long clientId, RequeteAjoutAdresse request) {
    Client client = getClientById(clientId);

    // Si c'est l'adresse principale, désactiver les autres
    if (Boolean.TRUE.equals(request.getEstPrincipale())) {
      repositoryAdresse.resetAutresAdressesPrincipales(client.getId(), null);
    }

    Adresse adresse = new Adresse(
        request.getLibelle(),
        request.getLatitude(),
        request.getLongitude(),
        request.getDetails(),
        client);
    adresse.setVille(request.getVille());
    adresse.setQuartier(request.getQuartier());
    adresse.setRue(request.getRue());
    adresse.setEstPrincipale(request.getEstPrincipale() != null ? request.getEstPrincipale() : false);
    adresse.setInstructionsSupplementaires(request.getInstructionsSupplementaires());

    return repositoryAdresse.save(adresse);
  }

  // ============ UPDATE ============

  public Adresse update(Long id, RequeteUpdateAdresse request) {
    Adresse adresse = getById(id);

    if (request.getLibelle() != null) {
      adresse.setLibelle(request.getLibelle());
    }
    if (request.getLatitude() != null) {
      adresse.setLatitude(request.getLatitude());
    }
    if (request.getLongitude() != null) {
      adresse.setLongitude(request.getLongitude());
    }
    if (request.getDetails() != null) {
      adresse.setDetails(request.getDetails());
    }
    if (request.getVille() != null) {
      adresse.setVille(request.getVille());
    }
    if (request.getQuartier() != null) {
      adresse.setQuartier(request.getQuartier());
    }
    if (request.getRue() != null) {
      adresse.setRue(request.getRue());
    }
    if (request.getEstPrincipale() != null) {
      // Si on définit comme principale, désactiver les autres
      if (Boolean.TRUE.equals(request.getEstPrincipale())) {
        repositoryAdresse.resetAutresAdressesPrincipales(adresse.getClient().getId(), id);
      }
      adresse.setEstPrincipale(request.getEstPrincipale());
    }
    if (request.getInstructionsSupplementaires() != null) {
      adresse.setInstructionsSupplementaires(request.getInstructionsSupplementaires());
    }

    return repositoryAdresse.save(adresse);
  }

  // ============ DELETE ============

  public void delete(Long id) {
    Adresse adresse = getById(id);
    repositoryAdresse.delete(adresse);
  }

  // ============ SET PRIMARY ============

  public Adresse setPrimary(Long id) {
    Adresse adresse = getById(id);

    // Désactiver toutes les autres adresses principales du client
    repositoryAdresse.resetAutresAdressesPrincipales(adresse.getClient().getId(), id);

    // Définir celle-ci comme principale
    adresse.setEstPrincipale(true);

    return repositoryAdresse.save(adresse);
  }

  // ============ HELPER METHODS ============

  private Client getClientById(Long id) {
    return utilisateurRepository.findById(java.util.UUID.fromString(id.toString()))
        .filter(u -> u instanceof Client)
        .map(u -> (Client) u)
        .orElseThrow(() -> new ExceptionRessourceNonTrouvee(String.format(MessagesFrancais.CLIENT_NON_TROUVE, id)));
  }
}
