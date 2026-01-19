package malick.devweb.sett_back.dto.reponses;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import malick.devweb.sett_back.entity.enums.StatusPaiementEnum;
import malick.devweb.sett_back.entity.enums.StatusServiceEnum;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Réponse pour les informations de réservation")
public class ReponseReservation {

    @Schema(description = "ID unique de la réservation", example = "123e4567-e89b-12d3-a456-426614174000")
    private UUID id;

    @Schema(description = "Numéro de réservation", example = "RES1640995200000")
    private String numeroReservation;

    @Schema(description = "Informations du client")
    private ReponseClientSimple client;

    @Schema(description = "Informations du service")
    private ReponseServiceSimple service;

    @Schema(description = "Liste des options sélectionnées")
    private List<ReponseOptionServiceSimple> options;

    @Schema(description = "Adresse de service")
    private ReponseAdresseReservation adresse;

    @Schema(description = "Date et heure planifiées")
    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss")
    private LocalDateTime datePlanifiee;

    @Schema(description = "Date et heure de début réel")
    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss")
    private LocalDateTime dateDebutReelle;

    @Schema(description = "Date et heure de fin réel")
    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss")
    private LocalDateTime dateFinReelle;

    @Schema(description = "Statut de la réservation")
    private StatusServiceEnum statut;

    @Schema(description = "Prix total", example = "25000.0")
    private Double prixTotal;

    @Schema(description = "Statut du paiement")
    private StatusPaiementEnum statutPaiement;

    @Schema(description = "Méthode de paiement", example = "ORANGE_MONEY")
    private String methodePaiement;

    @Schema(description = "Informations de l'agent assigné")
    private ReponseAgentSimple agent;

    @Schema(description = "Notes du client")
    private String notesClient;

    @Schema(description = "Notes internes")
    private String notesInternes;

    @Schema(description = "Note du service (1-5)")
    private Integer noteService;

    @Schema(description = "Commentaire du service")
    private String commentaireService;

    @Schema(description = "Raison d'annulation")
    private String raisonAnnulation;

    @Schema(description = "Date de création")
    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss")
    private LocalDateTime dateCreation;

    @Schema(description = "Date de dernière modification")
    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss")
    private LocalDateTime dateModification;

    @Schema(description = "Date de dernière modification de statut")
    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss")
    private LocalDateTime dateModificationStatut;

    // Classes internes pour éviter les références circulaires

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ReponseClientSimple {
        private String id;
        private String nomComplet;
        private String email;
        private String numeroTelephone;
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ReponseServiceSimple {
        private Long id;
        private String nom;
        private String description;
        private Double prixBase;
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ReponseOptionServiceSimple {
        private Long id;
        private String nom;
        private Double prix;
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ReponseAgentSimple {
        private String id;
        private String nomComplet;
        private String numeroTelephone;
        private String email;
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ReponseAdresseReservation {
        private Double latitude;
        private Double longitude;
        private String details;
        private String ville;
        private String quartier;
        private String rue;
        private String instructions;
    }
}
