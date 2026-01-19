package malick.devweb.sett_back.dto.reponses;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ReponseStatistiques {

    // Dashboard principal
    private String periode;
    private DashboardData dashboard;

    // Données détaillées pour exports
    private List<RevenueData> revenues;
    private List<ClientData> clients;
    private List<AgentData> agents;
    private List<ServiceData> services;

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class DashboardData {
        private RevenueStats chiffreAffaires;
        private ReservationStats reservations;
        private PaymentStats paiements;
        private ClientStats clients;
        private AgentStats agents;
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class RevenueStats {
        private BigDecimal jour;
        private BigDecimal mois;
        private BigDecimal annee;
        private String evolution;
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ReservationStats {
        private Integer total;
        private Integer confirmees;
        private Integer enCours;
        private Integer terminees;
        private Integer annulees;
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class PaymentStats {
        private BigDecimal tauxReussite;
        private String moyenPaiement;
        private String delaiMoyenConfirmation;
        private BigDecimal volumeTotal;
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ClientStats {
        private Integer nouveaux;
        private Integer total;
        private BigDecimal satisfactionMoyenne;
        private BigDecimal depenseMoyenne;
        private BigDecimal tauxRetention;
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class AgentStats {
        private Integer actifs;
        private BigDecimal performanceMoyenne;
        private String chargesTravail;
        private Integer servicesRealises;
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class RevenueData {
        private LocalDate date;
        private String periode;
        private BigDecimal montant;
        private String groupBy;
        private String categorie;
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ClientData {
        private String id;
        private String nom;
        private Integer nombreReservations;
        private BigDecimal montantTotal;
        private BigDecimal satisfactionMoyenne;
        private LocalDate derniereReservation;
        private String statut;
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class AgentData {
        private String id;
        private String nom;
        private Integer servicesRealises;
        private BigDecimal chiffreAffaires;
        private BigDecimal noteMoyenne;
        private BigDecimal tauxOccupation;
        private String statut;
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ServiceData {
        private String id;
        private String nom;
        private String categorie;
        private Integer nombreReservations;
        private BigDecimal revenusGeneres;
        private BigDecimal satisfactionMoyenne;
        private BigDecimal prixMoyen;
    }
}
