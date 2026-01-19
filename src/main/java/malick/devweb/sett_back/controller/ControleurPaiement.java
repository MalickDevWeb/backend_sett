package malick.devweb.sett_back.controller;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import malick.devweb.sett_back.dto.reponses.ReponseMethodePaiement;
import malick.devweb.sett_back.dto.reponses.ReponsePaiement;
import malick.devweb.sett_back.dto.requetes.RequetePaiement;
import malick.devweb.sett_back.entity.enums.StatusPaiementEnum;
import malick.devweb.sett_back.service.ServicePaiement;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/payments")
@RequiredArgsConstructor
@Slf4j
public class ControleurPaiement {

    private final ServicePaiement servicePaiement;

    /**
     * POST /api/payments/initiate - Initier un paiement
     */
    @PostMapping("/initiate")
    @PreAuthorize("hasRole('CLIENT')")
    public ResponseEntity<ReponsePaiement> initierPaiement(
            @Valid @RequestBody RequetePaiement requete,
            Authentication authentication) {

        UUID clientId = getClientIdFromAuthentication(authentication);
        ReponsePaiement paiement = servicePaiement.initierPaiement(requete, clientId);

        return ResponseEntity.ok(paiement);
    }

    /**
     * GET /api/payments/{id} - Consulter le statut d'un paiement
     */
    @GetMapping("/{id}")
    @PreAuthorize("hasRole('CLIENT') or hasRole('ADMIN')")
    public ResponseEntity<ReponsePaiement> consulterPaiement(
            @PathVariable String id,
            Authentication authentication) {

        UUID clientId = hasRole(authentication, "CLIENT") ? getClientIdFromAuthentication(authentication) : null;
        ReponsePaiement paiement = servicePaiement.consulterPaiement(id, clientId);

        return ResponseEntity.ok(paiement);
    }

    /**
     * POST /api/payments/{id}/confirm - Confirmer un paiement (webhook)
     */
    @PostMapping("/{id}/confirm")
    public ResponseEntity<Void> confirmerPaiement(
            @PathVariable String id,
            @RequestParam String referenceExterne,
            @RequestParam String status,
            @RequestParam(required = false) String montantRecu) {

        // Pour webhooks externes, pas d'authentification JWT
        servicePaiement.confirmerPaiement(referenceExterne, status,
            montantRecu != null ? java.math.BigDecimal.valueOf(Double.parseDouble(montantRecu)) : null);

        return ResponseEntity.ok().build();
    }

    /**
     * PATCH /api/payments/{id}/cancel - Annuler un paiement
     */
    @PatchMapping("/{id}/cancel")
    @PreAuthorize("hasRole('CLIENT') or hasRole('ADMIN')")
    public ResponseEntity<Void> annulerPaiement(
            @PathVariable String id,
            @RequestParam String raison,
            Authentication authentication) {

        UUID clientId = hasRole(authentication, "CLIENT") ? getClientIdFromAuthentication(authentication) : null;
        servicePaiement.annulerPaiement(id, raison, clientId);

        return ResponseEntity.ok().build();
    }

    /**
     * POST /api/payments/{id}/refund - Demander un remboursement
     */
    @PostMapping("/{id}/refund")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> rembourserPaiement(
            @PathVariable String id,
            @Valid @RequestBody RequetePaiement requeteRemboursement) {

        servicePaiement.rembourserPaiement(id,
            requeteRemboursement.getMontantRemboursement(),
            requeteRemboursement.getRaison(),
            requeteRemboursement.getMethodeRemboursement());

        return ResponseEntity.ok().build();
    }

    /**
     * GET /api/payments/history - Historique des paiements
     */
    @GetMapping("/history")
    @PreAuthorize("hasRole('CLIENT') or hasRole('ADMIN')")
    public ResponseEntity<Page<ReponsePaiement>> getHistoriquePaiements(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) String status,
            Authentication authentication) {

        Pageable pageable = PageRequest.of(page, size);
        UUID clientId = hasRole(authentication, "CLIENT") ? getClientIdFromAuthentication(authentication) : null;

        Page<ReponsePaiement> historique = servicePaiement.getHistoriquePaiements(clientId, pageable);
        return ResponseEntity.ok(historique);
    }

    /**
     * GET /api/payments/methods - Méthodes de paiement disponibles
     */
    @GetMapping("/methods")
    public ResponseEntity<List<ReponseMethodePaiement>> getMethodesPaiement() {
        List<ReponseMethodePaiement> methodes = servicePaiement.getMethodesPaiement();
        return ResponseEntity.ok(methodes);
    }

    /**
     * POST /api/payments/webhook/orange-money - Webhook Orange Money
     */
    @PostMapping("/webhook/orange-money")
    public ResponseEntity<Void> webhookOrangeMoney(@RequestBody String payload) {
        // TODO: Implémenter la logique spécifique Orange Money
        log.info("Webhook Orange Money reçu: {}", payload);
        return ResponseEntity.ok().build();
    }

    /**
     * POST /api/payments/webhook/wave - Webhook Wave
     */
    @PostMapping("/webhook/wave")
    public ResponseEntity<Void> webhookWave(@RequestBody String payload) {
        // TODO: Implémenter la logique spécifique Wave
        log.info("Webhook Wave reçu: {}", payload);
        return ResponseEntity.ok().build();
    }

    /**
     * GET /api/payments/stats/daily - Statistiques de paiement journalières
     */
    @GetMapping("/stats/daily")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<String> getStatsJournalieres() {
        // TODO: Implémenter les statistiques journalières
        return ResponseEntity.ok("Statistiques journalières - À implémenter");
    }

    /**
     * GET /api/payments/pending - Paiements en attente
     */
    @GetMapping("/pending")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<List<ReponsePaiement>> getPaiementsEnAttente() {
        List<ReponsePaiement> paiements = servicePaiement.getPaiementsEnAttente();
        return ResponseEntity.ok(paiements);
    }

    /**
     * PATCH /api/payments/{id}/status - Forcer le statut d'un paiement
     */
    @PatchMapping("/{id}/status")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> forcerStatutPaiement(
            @PathVariable String id,
            @RequestParam StatusPaiementEnum statut) {

        servicePaiement.forcerStatutPaiement(id, statut);
        return ResponseEntity.ok().build();
    }

    /**
     * GET /api/payments/{id}/receipt - Récupérer le reçu de paiement
     */
    @GetMapping("/{id}/receipt")
    @PreAuthorize("hasRole('CLIENT')")
    public ResponseEntity<String> getRecuPaiement(
            @PathVariable String id,
            Authentication authentication) {

        UUID clientId = getClientIdFromAuthentication(authentication);
        // TODO: Implémenter la génération de reçu
        return ResponseEntity.ok("Reçu de paiement - À implémenter");
    }

    /**
     * POST /api/payments/test - Paiement de test
     */
    @PostMapping("/test")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<String> paiementTest(@Valid @RequestBody RequetePaiement requete) {
        // TODO: Implémenter le paiement de test
        return ResponseEntity.ok("Paiement de test - À implémenter");
    }

    // ============================
    // Méthodes utilitaires
    // ============================

    private UUID getClientIdFromAuthentication(Authentication authentication) {
        // TODO: Implémenter l'extraction de l'ID client depuis le JWT
        return UUID.randomUUID(); // Placeholder
    }

    private boolean hasRole(Authentication authentication, String role) {
        return authentication.getAuthorities().stream()
                .anyMatch(auth -> auth.getAuthority().equals("ROLE_" + role));
    }
}
