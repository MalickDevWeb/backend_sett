package malick.devweb.sett_back.service;

import malick.devweb.sett_back.core.abstractClasse.UtilisateurAbstrait;
import malick.devweb.sett_back.dto.requetes.RequeteAjoutAdresse;
import malick.devweb.sett_back.dto.requetes.RequeteCreationClient;
import malick.devweb.sett_back.dto.requetes.RequeteModificationClient;
import malick.devweb.sett_back.dto.requetes.RequeteModificationProfilClient;
import malick.devweb.sett_back.dto.requetes.RequeteUpdateAdresse;
import malick.devweb.sett_back.entity.Adresse;
import malick.devweb.sett_back.entity.Client;
import malick.devweb.sett_back.exception.ExceptionRessourceNonTrouvee;
import malick.devweb.sett_back.repository.RepositoryAdresse;
import malick.devweb.sett_back.repository.UtilisateurRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class ServiceClient {

  @Autowired
  private UtilisateurRepository utilisateurRepository;

  @Autowired
  private RepositoryAdresse repositoryAdresse;

  /**
   * Récupérer tous les clients avec pagination et recherche
   */
  public Page<Client> getTousLesClients(Pageable pageable, String searchTerm) {
    Page<UtilisateurAbstrait> allUsers = utilisateurRepository.findAll(pageable);
    // Filtrer pour ne garder que les Clients
    List<Client> clientsList = allUsers.getContent().stream()
        .filter(u -> u instanceof Client)
        .map(u -> (Client) u)
        .collect(Collectors.toList());
    return new PageImpl<>(clientsList, pageable, allUsers.getTotalElements());
  }

  /**
   * Récupérer un client par ID
   */
  public Client getClientById(Long id) {
    return utilisateurRepository.findById(java.util.UUID.fromString(id.toString()))
        .filter(u -> u instanceof Client)
        .map(u -> (Client) u)
        .orElseThrow(() -> new ExceptionRessourceNonTrouvee("Client non trouvé avec l'ID: " + id));
  }

  /**
   * Chercher un client par numéro de téléphone
   */
  public Client findByNumeroTelephone(String numeroTelephone) {
    return (Client) utilisateurRepository.findByNumeroTelephone(numeroTelephone)
        .orElseThrow(() -> new ExceptionRessourceNonTrouvee("Aucun client trouvé avec ce numéro de téléphone"));
  }

  /**
   * Chercher un client par email
   */
  public Client findByEmail(String email) {
    return (Client) utilisateurRepository.findByEmail(email)
        .filter(u -> u instanceof Client)
        .orElseThrow(() -> new ExceptionRessourceNonTrouvee("Aucun client trouvé avec cet email"));
  }

  /**
   * Créer un nouveau client
   */
  @Transactional
  public Client creerClient(RequeteCreationClient request) {
    // Vérifier que le numéro de téléphone n'existe pas
    if (utilisateurRepository.findByNumeroTelephone(request.getNumeroTelephone()).isPresent()) {
      throw new IllegalArgumentException("Ce numéro de téléphone est déjà utilisé");
    }

    // Vérifier que l'email n'existe pas
    if (utilisateurRepository.findByEmail(request.getEmail()).isPresent()) {
      throw new IllegalArgumentException("Cet email est déjà utilisé");
    }

    Client client = new Client();
    client.setNumeroTelephone(request.getNumeroTelephone());
    client.setNomComplet(request.getNomComplet());
    client.setEmail(request.getEmail());
    client.setLanguePreferee(request.getLanguePreferee() != null ? request.getLanguePreferee() : "fr");
    client.setPreferenceNotifications(
        request.getPreferenceNotifications() != null ? request.getPreferenceNotifications() : true);
    client.activer();
    client.setEstVerifie(false);

    return utilisateurRepository.save(client);
  }

  /**
   * Modifier les informations d'un client
   */
  @Transactional
  public Client modifierClient(Long id, RequeteModificationClient request) {
    Client client = getClientById(id);

    // Vérifier les duplicatas si l'email change
    if (!client.getEmail().equals(request.getEmail())) {
      if (utilisateurRepository.findByEmail(request.getEmail()).isPresent()) {
        throw new IllegalArgumentException("Cet email est déjà utilisé");
      }
    }

    // Vérifier les duplicatas si le téléphone change
    if (request.getNumeroTelephone() != null &&
        !client.getNumeroTelephone().equals(request.getNumeroTelephone())) {
      if (utilisateurRepository.findByNumeroTelephone(request.getNumeroTelephone()).isPresent()) {
        throw new IllegalArgumentException("Ce numéro de téléphone est déjà utilisé");
      }
      client.setNumeroTelephone(request.getNumeroTelephone());
    }

    client.setNomComplet(request.getNomComplet());
    client.setEmail(request.getEmail());

    if (request.getLanguePreferee() != null) {
      client.setLanguePreferee(request.getLanguePreferee());
    }

    if (request.getPreferenceNotifications() != null) {
      client.setPreferenceNotifications(request.getPreferenceNotifications());
    }

    if (request.getPreferencesContact() != null) {
      client.setPreferencesContact(request.getPreferencesContact());
    }

    return utilisateurRepository.save(client);
  }

  /**
   * Supprimer (désactiver) un client
   */
  @Transactional
  public void supprimerClient(Long id) {
    Client client = getClientById(id);
    client.desactiver();
    utilisateurRepository.save(client);
  }

  /**
   * Activer/Désactiver un client
   */
  @Transactional
  public Client toggleActive(Long id, Boolean actif) {
    Client client = getClientById(id);
    if (Boolean.TRUE.equals(actif)) {
      client.activer();
    } else {
      client.desactiver();
    }
    return utilisateurRepository.save(client);
  }

  /**
   * Marquer un client comme vérifié
   */
  @Transactional
  public Client verifyClient(Long id) {
    Client client = getClientById(id);
    client.setEstVerifie(true);
    return utilisateurRepository.save(client);
  }

  /**
   * Modifier le profil d'un client
   */
  @Transactional
  public Client modifierProfil(Client client, RequeteModificationProfilClient request) {
    // Vérifier que l'email n'est pas déjà utilisé par un autre utilisateur (seulement si fourni)
    if (request.getEmail() != null && !client.getEmail().equals(request.getEmail())) {
      utilisateurRepository.findByEmail(request.getEmail()).ifPresent(u -> {
        throw new IllegalArgumentException("Cet email est déjà utilisé");
      });
      client.setEmail(request.getEmail());
    }

    // Mettre à jour les informations
    client.setNomComplet(request.getNomComplet());

    if (request.getLanguePreferee() != null) {
      client.setLanguePreferee(request.getLanguePreferee());
    }

    if (request.getPreferenceNotifications() != null) {
      client.setPreferenceNotifications(request.getPreferenceNotifications());
    }

    if (request.getPreferencesContact() != null) {
      client.setPreferencesContact(request.getPreferencesContact());
    }

    return utilisateurRepository.save(client);
  }

  /**
   * Ajouter une adresse à un client
   */
  @Transactional
  public Adresse ajouterAdresse(Client client, RequeteAjoutAdresse request) {
    // Si c'est l'adresse principale, désactiver les autres
    if (Boolean.TRUE.equals(request.getEstPrincipale())) {
      client.getAdresses().forEach(addr -> addr.setEstPrincipale(false));
    }

    Adresse adresse = new Adresse();
    adresse.setLibelle(request.getLibelle());
    adresse.setLatitude(request.getLatitude());
    adresse.setLongitude(request.getLongitude());
    adresse.setDetails(request.getDetails());
    adresse.setVille(request.getVille());
    adresse.setQuartier(request.getQuartier());
    adresse.setRue(request.getRue());
    adresse.setEstPrincipale(request.getEstPrincipale());
    adresse.setInstructionsSupplementaires(request.getInstructionsSupplementaires());

    client.ajouterAdresse(adresse);
    utilisateurRepository.save(client);

    return adresse;
  }

  /**
   * Modifier une adresse d'un client
   */
  @Transactional
  public Adresse modifierAdresse(Client client, Long adresseId, RequeteUpdateAdresse request) {
    Adresse adresse = client.getAdresses().stream()
        .filter(addr -> addr.getId().equals(adresseId))
        .findFirst()
        .orElseThrow(() -> new ExceptionRessourceNonTrouvee("Adresse non trouvée"));

    // Si c'est l'adresse principale, désactiver les autres
    if (Boolean.TRUE.equals(request.getEstPrincipale())) {
      client.getAdresses().forEach(addr -> addr.setEstPrincipale(false));
    }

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
      adresse.setEstPrincipale(request.getEstPrincipale());
    }
    if (request.getInstructionsSupplementaires() != null) {
      adresse.setInstructionsSupplementaires(request.getInstructionsSupplementaires());
    }

    return repositoryAdresse.save(adresse);
  }

  /**
   * Supprimer une adresse d'un client
   */
  @Transactional
  public void supprimerAdresse(Client client, Long adresseId) {
    Adresse adresse = client.getAdresses().stream()
        .filter(addr -> addr.getId().equals(adresseId))
        .findFirst()
        .orElseThrow(() -> new ExceptionRessourceNonTrouvee("Adresse non trouvée"));

    client.getAdresses().remove(adresse);
    repositoryAdresse.delete(adresse);
    utilisateurRepository.save(client);
  }

}
