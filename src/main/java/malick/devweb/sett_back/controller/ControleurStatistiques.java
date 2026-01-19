package malick.devweb.sett_back.controller;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import malick.devweb.sett_back.dto.reponses.ReponseStatistiques;
import malick.devweb.sett_back.dto.reponses.ReponseStatistiques.*;
import malick.devweb.sett_back.service.ServiceStatistiques;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/api/stats")
@RequiredArgsConstructor
@Slf4j
public class ControleurStatistiques {

    private final ServiceStatistiques serviceStatistiques;

    /**
     * GET /api/stats/dashboard - Tableau de bord principal
     */
    @GetMapping("/dashboard")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ReponseStatistiques> getDashboard() {
        ReponseStatistiques dashboard = serviceStatistiques.getDashboard();
        return ResponseEntity.ok(dashboard);
    }

    /**
     * GET /api/stats/revenue - Statistiques de revenus
     */
    @GetMapping("/revenue")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<List<RevenueData>> getRevenueStats(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime dateDebut,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime dateFin,
            @RequestParam(defaultValue = "jour") String groupBy) {

        List<RevenueData> revenues = serviceStatistiques.getRevenueStats(dateDebut, dateFin, groupBy);
        return ResponseEntity.ok(revenues);
    }

    /**
     * GET /api/stats/clients - Statistiques clients
     */
    @GetMapping("/clients")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<List<ClientData>> getClientStats() {
        List<ClientData> clients = serviceStatistiques.getClientStats();
        return ResponseEntity.ok(clients);
    }

    /**
     * GET /api/stats/agents - Performance des agents
     */
    @GetMapping("/agents")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<List<AgentData>> getAgentStats() {
        List<AgentData> agents = serviceStatistiques.getAgentStats();
        return ResponseEntity.ok(agents);
    }

    /**
     * GET /api/stats/services - Popularité des services
     */
    @GetMapping("/services")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<List<ServiceData>> getServiceStats() {
        List<ServiceData> services = serviceStatistiques.getServiceStats();
        return ResponseEntity.ok(services);
    }

    /**
     * GET /api/stats/export - Export des données statistiques
     */
    @GetMapping("/export")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<String> exportStats(
            @RequestParam String type,
            @RequestParam String format,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime dateDebut,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime dateFin) {

        // TODO: Implémenter l'export selon le type et format demandés
        String message = String.format("Export %s au format %s - À implémenter", type, format);
        return ResponseEntity.ok(message);
    }
}
