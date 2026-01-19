package malick.devweb.sett_back.service;

import malick.devweb.sett_back.dto.reponses.ReponseNominatim;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.client.RestClientException;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class ServiceValidationGeographique {

    private static final String NOMINATIM_URL = "https://nominatim.openstreetmap.org/search";
    private static final String SENEGAL_BOUNDS = "viewbox=-17.5,-11.3,16.7,12.0"; // Limites du Sénégal

    @Autowired
    private ServiceLocalitesJson serviceLocalitesJson;

    @Autowired
    private RestTemplate restTemplate;

    /**
     * Valide si une ville existe au Sénégal
     */
    public boolean validerVilleSenegal(String ville) {
        if (ville == null || ville.trim().isEmpty()) {
            return true; // Ville optionnelle
        }

        // Vérifier dans notre base JSON
        if (serviceLocalitesJson.villeExiste(ville.trim())) {
            return true;
        }

        // Sinon, interroger Nominatim
        return rechercherVilleNominatim(ville.trim());
    }

    /**
     * Valide si un quartier existe dans une ville donnée
     */
    public boolean validerQuartierDansVille(String quartier, String ville) {
        if (quartier == null || quartier.trim().isEmpty()) {
            return true; // Quartier optionnel
        }

        if (ville == null || ville.trim().isEmpty()) {
            return false; // Si quartier fourni, ville obligatoire
        }

        // Vérifier dans notre base JSON
        if (serviceLocalitesJson.quartierExisteDansVille(quartier.trim(), ville.trim())) {
            return true;
        }

        // Sinon, interroger Nominatim
        return rechercherQuartierNominatim(quartier.trim(), ville.trim());
    }

    /**
     * Recherche une ville via Nominatim API
     */
    @Cacheable(value = "villesSenegal", key = "#ville")
    private boolean rechercherVilleNominatim(String ville) {
        try {
            String url = String.format("%s?q=%s&countrycodes=sn&format=json&limit=1&%s",
                NOMINATIM_URL,
                ville.replace(" ", "+"),
                SENEGAL_BOUNDS);

            ResponseEntity<ReponseNominatim[]> response = restTemplate.getForEntity(url, ReponseNominatim[].class);

            if (response.getBody() != null && response.getBody().length > 0) {
                ReponseNominatim result = response.getBody()[0];


                return true;
            }

        } catch (RestClientException e) {
            // En cas d'erreur API, on considère comme valide pour ne pas bloquer
            return true;
        }

        return false;
    }

    /**
     * Recherche un quartier dans une ville via Nominatim
     */
    @Cacheable(value = "quartiersSenegal", key = "#quartier + '_' + #ville")
    private boolean rechercherQuartierNominatim(String quartier, String ville) {
        try {
            String query = quartier + ", " + ville;
            String url = String.format("%s?q=%s&countrycodes=sn&format=json&limit=5&%s",
                NOMINATIM_URL,
                query.replace(" ", "+"),
                SENEGAL_BOUNDS);

            ResponseEntity<ReponseNominatim[]> response = restTemplate.getForEntity(url, ReponseNominatim[].class);

            if (response.getBody() != null) {
                return Arrays.stream(response.getBody())
                    .anyMatch(result -> {
                        return estDansVille(result, ville);
                    });
            }

        } catch (RestClientException e) {
            return true; // En cas d'erreur, considérer valide
        }

        return false;
    }

    /**
     * Vérifie si le résultat Nominatim correspond à la ville demandée
     */
    private boolean estDansVille(ReponseNominatim result, String villeRecherchee) {
        if (result.getAddress() == null) return false;

        String villeResultat = result.getAddress().getCity() != null ?
            result.getAddress().getCity() : result.getAddress().getTown();

        return villeResultat != null &&
               villeResultat.equalsIgnoreCase(villeRecherchee.trim());
    }


    /**
     * Valide les coordonnées GPS pour qu'elles soient au Sénégal
     */
    public boolean validerCoordonneesSenegal(Double latitude, Double longitude) {
        if (latitude == null || longitude == null) {
            return false;
        }

        // Limites approximatives du Sénégal
        return latitude >= 12.0 && latitude <= 16.7 &&
               longitude >= -17.5 && longitude <= -11.3;
    }

    /**
     * Recherche d'adresses via Nominatim API
     */
    public List<ReponseNominatim> rechercherAdresses(String query, String type, int limit) {
        try {
            String url = String.format("%s?q=%s&countrycodes=sn&format=json&limit=%d&%s",
                NOMINATIM_URL,
                query.replace(" ", "+"),
                limit,
                SENEGAL_BOUNDS);

            ResponseEntity<ReponseNominatim[]> response = restTemplate.getForEntity(url, ReponseNominatim[].class);

            if (response.getBody() != null) {
                return Arrays.asList(response.getBody());
            }

        } catch (RestClientException e) {
            // Retourner liste vide en cas d'erreur
        }

        return Arrays.asList();
    }

    /**
     * Reverse geocoding - Coordonnées vers adresse
     */
    public ReponseNominatim reverseGeocode(Double lat, Double lon) {
        try {
            // Vérifier d'abord que les coordonnées sont valides pour le Sénégal
            if (!validerCoordonneesSenegal(lat, lon)) {
                return null; // Coordonnées hors du Sénégal
            }

            String url = String.format("https://nominatim.openstreetmap.org/reverse?lat=%.6f&lon=%.6f&format=json&countrycodes=sn&zoom=18&addressdetails=1",
                lat, lon);

            ResponseEntity<ReponseNominatim> response = restTemplate.getForEntity(url, ReponseNominatim.class);

            ReponseNominatim result = response.getBody();

            // Vérifier que le résultat contient bien une adresse au Sénégal
            if (result != null && result.getAddress() != null &&
                "sn".equalsIgnoreCase(result.getAddress().getCountry_code())) {
                return result;
            }

            return null;

        } catch (RestClientException e) {
            // En cas d'erreur API, essayer avec des coordonnées légèrement ajustées
            try {
                // Essayer avec une précision réduite
                String url = String.format("https://nominatim.openstreetmap.org/reverse?lat=%.4f&lon=%.4f&format=json&countrycodes=sn",
                    lat, lon);
                ResponseEntity<ReponseNominatim> response = restTemplate.getForEntity(url, ReponseNominatim.class);
                return response.getBody();
            } catch (RestClientException e2) {
                return null;
            }
        }
    }

    /**
     * Récupère la liste des villes sénégalaises
     */
    public List<String> getVillesSenegal() {
        return serviceLocalitesJson.getToutesLesVilles();
    }

    /**
     * Récupère les quartiers d'une ville
     */
    public List<String> getQuartiersVille(String ville) {
        return serviceLocalitesJson.getQuartiersParVille(ville);
    }
}
