package malick.devweb.sett_back.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Service;

import jakarta.annotation.PostConstruct;
import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class ServiceLocalitesJson {

    private final ObjectMapper objectMapper = new ObjectMapper();
    private JsonNode senegalData;
    private Map<String, List<String>> villesParRegion = new HashMap<>();
    private Map<String, List<String>> quartiersParVille = new HashMap<>();
    private List<String> toutesLesVilles = new ArrayList<>();

    @PostConstruct
    public void init() throws IOException {
        // Charger le fichier JSON au démarrage
        ClassPathResource resource = new ClassPathResource("localites-senegal.json");
        senegalData = objectMapper.readTree(resource.getInputStream());

        // Préparer les index pour recherche rapide
        preparerIndex();
    }

    private void preparerIndex() {
        // Index des villes par région
        JsonNode regions = senegalData.path("senegal").path("regions");
        for (JsonNode region : regions) {
            String regionNom = region.path("nom").asText();
            List<String> villes = new ArrayList<>();

            JsonNode departements = region.path("departements");
            for (JsonNode departement : departements) {
                JsonNode communes = departement.path("communes");
                for (JsonNode commune : communes) {
                    String communeNom = commune.path("nom").asText();

                    // Pour Dakar et Thiès, extraire la vraie ville depuis les communes
                    String villeNom;
                    if (communeNom.contains("Dakar") || communeNom.contains("Plateau")) {
                        villeNom = "Dakar";
                    } else if (communeNom.contains("Pikine") || communeNom.contains("Thiaroye") || communeNom.contains("Dagoudane")) {
                        villeNom = "Pikine";
                    } else if (communeNom.contains("Guédiawaye")) {
                        villeNom = "Guédiawaye";
                    } else if (communeNom.contains("Rufisque") || communeNom.contains("Bargny") || communeNom.contains("Sébikhotane") || communeNom.contains("Diamniadio")) {
                        villeNom = "Rufisque";
                    } else if (communeNom.equals("Thiès") || communeNom.equals("Pout") || communeNom.equals("Notto") || communeNom.equals("Tassette")) {
                        villeNom = "Thiès";
                    } else if (communeNom.equals("Tivaouane") || communeNom.equals("Méouane") || communeNom.equals("Mérina Dakhar")) {
                        villeNom = "Tivaouane";
                    } else if (communeNom.equals("Mbour") || communeNom.equals("Saly Portudal") || communeNom.equals("Joal-Fadiouth")) {
                        villeNom = "Mbour";
                    } else if (communeNom.equals("Keur Moussa") || communeNom.equals("Sessène") || communeNom.equals("Fissel")) {
                        villeNom = "Keur Moussa";
                    } else if (communeNom.equals("Diourbel") || communeNom.equals("Ndindy") || communeNom.equals("Ngohé") || communeNom.equals("Patar")) {
                        villeNom = "Diourbel";
                    } else if (communeNom.equals("Bambey") || communeNom.equals("Baba Garage") || communeNom.equals("Lambaye") || communeNom.equals("Ngogom")) {
                        villeNom = "Bambey";
                    } else if (communeNom.equals("Mbacké") || communeNom.equals("Kael") || communeNom.equals("Ndame")) {
                        villeNom = "Mbacké";
                    } else if (communeNom.equals("Touba")) {
                        villeNom = "Touba";
                    } else {
                        villeNom = communeNom; // Pour les autres régions
                    }

                    if (!villes.contains(villeNom)) {
                        villes.add(villeNom);
                    }
                    if (!toutesLesVilles.contains(villeNom)) {
                        toutesLesVilles.add(villeNom);
                    }

                    // Index des quartiers par ville (accumuler depuis toutes les communes de la ville)
                    List<String> quartiers = quartiersParVille.getOrDefault(villeNom, new ArrayList<>());
                    JsonNode quartiersNode = commune.path("quartiers");
                    for (JsonNode quartier : quartiersNode) {
                        String quartierNom = quartier.asText();
                        if (!quartiers.contains(quartierNom)) {
                            quartiers.add(quartierNom);
                        }
                    }
                    quartiersParVille.put(villeNom, quartiers);
                }
            }
            villesParRegion.put(regionNom, villes);
        }
    }

    /**
     * Vérifie si une ville existe au Sénégal
     */
    public boolean villeExiste(String ville) {
        if (ville == null || ville.trim().isEmpty()) {
            return false;
        }
        return toutesLesVilles.contains(ville.trim());
    }

    /**
     * Vérifie si un quartier existe dans une ville donnée
     */
    public boolean quartierExisteDansVille(String quartier, String ville) {
        if (quartier == null || quartier.trim().isEmpty()) {
            return true; // Quartier optionnel
        }
        if (ville == null || ville.trim().isEmpty()) {
            return false;
        }

        List<String> quartiers = quartiersParVille.get(ville.trim());
        if (quartiers == null) {
            return false;
        }

        return quartiers.contains(quartier.trim());
    }

    /**
     * Retourne toutes les villes du Sénégal
     */
    public List<String> getToutesLesVilles() {
        return new ArrayList<>(toutesLesVilles);
    }

    /**
     * Retourne les villes d'une région
     */
    public List<String> getVillesParRegion(String region) {
        return villesParRegion.getOrDefault(region, new ArrayList<>());
    }

    /**
     * Retourne les quartiers d'une ville
     */
    public List<String> getQuartiersParVille(String ville) {
        return quartiersParVille.getOrDefault(ville, new ArrayList<>());
    }

    /**
     * Retourne toutes les régions
     */
    public List<String> getToutesLesRegions() {
        List<String> regions = new ArrayList<>();
        JsonNode regionsNode = senegalData.path("senegal").path("regions");
        for (JsonNode region : regionsNode) {
            regions.add(region.path("nom").asText());
        }
        return regions;
    }

    /**
     * Recherche des villes par nom partiel
     */
    public List<String> rechercherVilles(String recherche) {
        if (recherche == null || recherche.trim().isEmpty()) {
            return getToutesLesVilles();
        }

        String rechercheLower = recherche.toLowerCase().trim();
        return toutesLesVilles.stream()
            .filter(ville -> ville.toLowerCase().contains(rechercheLower))
            .collect(ArrayList::new, (list, item) -> list.add(item), ArrayList::addAll);
    }

    /**
     * Recherche des quartiers par nom partiel dans une ville
     */
    public List<String> rechercherQuartiers(String ville, String recherche) {
        List<String> quartiers = getQuartiersParVille(ville);
        if (recherche == null || recherche.trim().isEmpty()) {
            return quartiers;
        }

        String rechercheLower = recherche.toLowerCase().trim();
        return quartiers.stream()
            .filter(quartier -> quartier.toLowerCase().contains(rechercheLower))
            .collect(ArrayList::new, (list, item) -> list.add(item), ArrayList::addAll);
    }

    /**
     * Obtenir les coordonnées d'une ville
     */
    public double[] getCoordonneesVille(String ville) {
        JsonNode regions = senegalData.path("senegal").path("regions");
        for (JsonNode region : regions) {
            JsonNode departements = region.path("departements");
            for (JsonNode departement : departements) {
                JsonNode communes = departement.path("communes");
                for (JsonNode commune : communes) {
                    if (commune.path("nom").asText().equals(ville)) {
                        double lat = commune.path("latitude").asDouble();
                        double lon = commune.path("longitude").asDouble();
                        return new double[]{lat, lon};
                    }
                }
            }
        }
        return null;
    }

    /**
     * Obtenir les informations complètes d'une ville
     */
    public JsonNode getInfoVille(String ville) {
        JsonNode regions = senegalData.path("senegal").path("regions");
        for (JsonNode region : regions) {
            JsonNode departements = region.path("departements");
            for (JsonNode departement : departements) {
                JsonNode communes = departement.path("communes");
                for (JsonNode commune : communes) {
                    if (commune.path("nom").asText().equals(ville)) {
                        return commune;
                    }
                }
            }
        }
        return null;
    }

    /**
     * Statistiques des données chargées
     */
    public Map<String, Integer> getStatistiques() {
        Map<String, Integer> stats = new HashMap<>();
        stats.put("regions", senegalData.path("senegal").path("regions").size());
        stats.put("villes", toutesLesVilles.size());
        stats.put("quartiers", quartiersParVille.values().stream().mapToInt(List::size).sum());
        return stats;
    }
}
