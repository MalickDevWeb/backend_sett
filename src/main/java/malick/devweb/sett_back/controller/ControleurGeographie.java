package malick.devweb.sett_back.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import malick.devweb.sett_back.dto.reponses.ReponseNominatim;
import malick.devweb.sett_back.service.ServiceValidationGeographique;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/geographie")
@Tag(name = "🌍 Géographie Sénégalaise", description = "Services géographiques complets pour le Sénégal - Villes, quartiers, validation GPS et recherche d'adresses\n\n" +
    "**Base de données couverte :**\n" +
    "- 3 régions principales (Dakar, Thiès, Diourbel)\n" +
    "- 44 communes officielles\n" +
    "- 1700+ quartiers détaillés\n" +
    "- Coordonnées GPS précises\n\n" +
    "**Fonctionnalités :**\n" +
    "- Recherche d'adresses Nominatim\n" +
    "- Reverse geocoding GPS → adresse\n" +
    "- Validation coordonnées Sénégal\n" +
    "- Listes villes/quartiers instantanées\n\n" +
    "**Utilisation :**\n" +
    "- Cartes interactives\n" +
    "- Validation adresses clients\n" +
    "- Géolocalisation services\n" +
    "- Calculs d'itinéraires")
public class ControleurGeographie {

    @Autowired
    private ServiceValidationGeographique serviceGeographique;

    /**
     * GET /api/geographie/search - Rechercher des adresses au Sénégal
     * [PRIORITY: P1 - HIGH]
     */
    @GetMapping("/search")
    // @PreAuthorize("hasAnyRole('CLIENT', 'AGENT', 'ADMIN')") // Temporairement désactivé pour tests
    @Operation(
        summary = "Rechercher des adresses au Sénégal",
        description = "Recherche des adresses, villes et quartiers au Sénégal via Nominatim API"
    )
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Résultats de recherche trouvés"),
        @ApiResponse(responseCode = "400", description = "Paramètres de recherche invalides")
    })
    public ResponseEntity<List<ReponseNominatim>> searchAddresses(
        @Parameter(description = "Terme de recherche (ville, quartier, adresse)", required = true)
        @RequestParam String q,

        @Parameter(description = "Type de recherche (address, city, town)", example = "address")
        @RequestParam(defaultValue = "address") String type,

        @Parameter(description = "Nombre maximum de résultats", example = "10")
        @RequestParam(defaultValue = "10") int limit
    ) {
        List<ReponseNominatim> results = serviceGeographique.rechercherAdresses(q, type, limit);
        return ResponseEntity.ok(results);
    }

    /**
     * GET /api/geographie/reverse - Reverse geocoding (coordonnées vers adresse)
     * [PRIORITY: P1 - HIGH]
     */
    @GetMapping("/reverse")
    // @PreAuthorize("hasAnyRole('CLIENT', 'AGENT', 'ADMIN')") // Temporairement désactivé pour tests
    @Operation(
        summary = "Reverse geocoding - Coordonnées vers adresse",
        description = "Convertit des coordonnées GPS en adresse lisible au Sénégal"
    )
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Adresse trouvée pour les coordonnées"),
        @ApiResponse(responseCode = "400", description = "Coordonnées invalides"),
        @ApiResponse(responseCode = "404", description = "Aucune adresse trouvée")
    })
    public ResponseEntity<ReponseNominatim> reverseGeocode(
        @Parameter(description = "Latitude", required = true, example = "14.6937")
        @RequestParam Double lat,

        @Parameter(description = "Longitude", required = true, example = "-17.4441")
        @RequestParam Double lon
    ) {
        ReponseNominatim address = serviceGeographique.reverseGeocode(lat, lon);
        if (address != null) {
            return ResponseEntity.ok(address);
        }
        return ResponseEntity.notFound().build();
    }

    /**
     * GET /api/geographie/validate-coordinates - Valider des coordonnées
     * [PRIORITY: P1 - HIGH]
     */
    @GetMapping("/validate-coordinates")
    // @PreAuthorize("hasAnyRole('CLIENT', 'AGENT', 'ADMIN')") // Temporairement désactivé pour tests
    @Operation(
        summary = "Valider des coordonnées GPS",
        description = "Vérifie si des coordonnées sont valides et situées au Sénégal"
    )
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Coordonnées validées"),
        @ApiResponse(responseCode = "400", description = "Coordonnées invalides")
    })
    public ResponseEntity<Map<String, Object>> validateCoordinates(
        @Parameter(description = "Latitude à valider", required = true)
        @RequestParam Double lat,

        @Parameter(description = "Longitude à valider", required = true)
        @RequestParam Double lon
    ) {
        Map<String, Object> response = new HashMap<>();

        boolean isValid = serviceGeographique.validerCoordonneesSenegal(lat, lon);
        response.put("valid", isValid);

        if (isValid) {
            response.put("message", "Coordonnées valides pour le Sénégal");
            response.put("region", "Sénégal");
        } else {
            response.put("message", "Coordonnées hors du territoire sénégalais");
            response.put("region", "Hors Sénégal");
        }

        return ResponseEntity.ok(response);
    }

    /**
     * GET /api/geographie/villes - Lister les villes du Sénégal
     * [PRIORITY: P1 - HIGH]
     */
    @GetMapping("/villes")
    // @PreAuthorize("hasAnyRole('CLIENT', 'AGENT', 'ADMIN')") // Temporairement désactivé pour tests
    @Operation(
        summary = "Lister les villes du Sénégal",
        description = "Retourne la liste des villes sénégalaises disponibles"
    )
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Liste des villes récupérée")
    })
    public ResponseEntity<List<String>> getVillesSenegal() {
        List<String> villes = serviceGeographique.getVillesSenegal();
        return ResponseEntity.ok(villes);
    }

    /**
     * GET /api/geographie/quartiers/{ville} - Lister les quartiers d'une ville
     * [PRIORITY: P1 - HIGH]
     */
    @GetMapping("/quartiers/{ville}")
    // @PreAuthorize("hasAnyRole('CLIENT', 'AGENT', 'ADMIN')") // Temporairement désactivé pour tests
    @Operation(
        summary = "Lister les quartiers d'une ville",
        description = "Retourne la liste complète des quartiers pour une ville donnée du Sénégal"
    )
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Liste des quartiers récupérée", content = @Content(schema = @Schema(type = "array", example = "[\"Plateau\", \"Kermel\", \"Médina\", \"Gorée\", \"Sandaga\"]"))),
        @ApiResponse(responseCode = "404", description = "Ville non trouvée")
    })
    public ResponseEntity<List<String>> getQuartiersVille(
        @Parameter(description = "Nom de la ville", required = true, example = "Dakar")
        @PathVariable String ville
    ) {
        List<String> quartiers = serviceGeographique.getQuartiersVille(ville);
        return ResponseEntity.ok(quartiers);
    }

    /**
     * GET /api/geographie/regions - Lister les régions du Sénégal
     * [PRIORITY: P1 - HIGH]
     */
    @GetMapping("/regions")
    // @PreAuthorize("hasAnyRole('CLIENT', 'AGENT', 'ADMIN')") // Temporairement désactivé pour tests
    @Operation(
        summary = "Lister les régions du Sénégal",
        description = "Retourne la liste des régions sénégalaises disponibles dans la base de données"
    )
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Liste des régions récupérée", content = @Content(schema = @Schema(type = "array", example = "[\"Dakar\", \"Thiès\", \"Diourbel\"]")))
    })
    public ResponseEntity<List<String>> getRegionsSenegal() {
        // Pour l'instant, retourner les régions codées en dur
        List<String> regions = List.of("Dakar", "Thiès", "Diourbel");
        return ResponseEntity.ok(regions);
    }
}
