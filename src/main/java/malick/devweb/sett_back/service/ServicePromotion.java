package malick.devweb.sett_back.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import malick.devweb.sett_back.dto.reponses.ReponsePromotion;
import malick.devweb.sett_back.dto.requetes.RequeteCreationPromotion;
import malick.devweb.sett_back.entity.Promotion;
import malick.devweb.sett_back.exception.ExceptionMetier;
import malick.devweb.sett_back.exception.ExceptionRessourceNonTrouvee;
import malick.devweb.sett_back.repository.PromotionRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class ServicePromotion {

  private final PromotionRepository promotionRepository;

  /**
   * Récupère toutes les promotions actives avec pagination
   */
  public Page<ReponsePromotion> getAllPromotionsActives(Pageable pageable) {
    Page<Promotion> promotions = promotionRepository.findByEstActifTrue(pageable);
    return promotions.map(this::convertToReponse);
  }

  /**
   * Récupère une promotion par ID
   */
  public ReponsePromotion getPromotionById(Long id) {
    Promotion promotion = promotionRepository.findById(id)
        .orElseThrow(() -> new ExceptionRessourceNonTrouvee("Promotion non trouvée"));

    return convertToReponse(promotion);
  }

  /**
   * Crée une nouvelle promotion
   */
  @Transactional
  public ReponsePromotion createPromotion(RequeteCreationPromotion request) {
    log.info("Création d'une nouvelle promotion: {}", request.getTitre());

    // Vérifier que le code promo est unique
    if (request.getCodePromo() != null &&
        promotionRepository.existsByCodePromo(request.getCodePromo())) {
      throw new ExceptionMetier("Ce code promo existe déjà");
    }

    Promotion promotion = new Promotion();
    promotion.setTitre(request.getTitre());
    promotion.setDescription(request.getDescription());
    promotion.setCodePromo(request.getCodePromo());
    promotion.setReductionPourcentage(request.getReductionPourcentage());
    promotion.setReductionFixe(request.getReductionFixe());
    promotion.setTypeReduction(request.getTypeReduction());
    promotion.setDateDebut(request.getDateDebut());
    promotion.setDateFin(request.getDateFin());
    promotion.setUtilisationMaximale(request.getUtilisationMaximale());
    promotion.setCategoriesCiblees(request.getCategoriesCiblees());
    promotion.setServicesCibles(request.getServicesCibles());
    promotion.setClientsCibles(request.getClientsCibles());
    promotion.setMontantMinimum(request.getMontantMinimum());
    promotion.setImageUrl(request.getImageUrl());
    promotion.setCouleurFond(request.getCouleurFond());
    promotion.setOrdreAffichage(request.getOrdreAffichage());

    Promotion savedPromotion = promotionRepository.save(promotion);
    log.info("Promotion créée avec succès: {}", savedPromotion.getId());

    return convertToReponse(savedPromotion);
  }

  /**
   * Met à jour une promotion
   */
  @Transactional
  public ReponsePromotion updatePromotion(Long id, RequeteCreationPromotion request) {
    Promotion promotion = promotionRepository.findById(id)
        .orElseThrow(() -> new ExceptionRessourceNonTrouvee("Promotion non trouvée"));

    // Mise à jour des champs
    if (request.getTitre() != null) {
      promotion.setTitre(request.getTitre());
    }
    if (request.getDescription() != null) {
      promotion.setDescription(request.getDescription());
    }
    if (request.getCodePromo() != null &&
        !request.getCodePromo().equals(promotion.getCodePromo())) {
      if (promotionRepository.existsByCodePromo(request.getCodePromo())) {
        throw new ExceptionMetier("Ce code promo existe déjà");
      }
      promotion.setCodePromo(request.getCodePromo());
    }
    if (request.getReductionPourcentage() != null) {
      promotion.setReductionPourcentage(request.getReductionPourcentage());
    }
    if (request.getReductionFixe() != null) {
      promotion.setReductionFixe(request.getReductionFixe());
    }
    if (request.getTypeReduction() != null) {
      promotion.setTypeReduction(request.getTypeReduction());
    }
    if (request.getDateDebut() != null) {
      promotion.setDateDebut(request.getDateDebut());
    }
    if (request.getDateFin() != null) {
      promotion.setDateFin(request.getDateFin());
    }
    if (request.getUtilisationMaximale() != null) {
      promotion.setUtilisationMaximale(request.getUtilisationMaximale());
    }

    Promotion updatedPromotion = promotionRepository.save(promotion);
    return convertToReponse(updatedPromotion);
  }

  /**
   * Supprime une promotion
   */
  @Transactional
  public void deletePromotion(Long id) {
    Promotion promotion = promotionRepository.findById(id)
        .orElseThrow(() -> new ExceptionRessourceNonTrouvee("Promotion non trouvée"));

    promotionRepository.delete(promotion);
    log.info("Promotion supprimée: {}", id);
  }

  /**
   * Valide et applique une promotion
   */
  public double appliquerPromotion(String codePromo, double montantOriginal) {
    Promotion promotion = promotionRepository.findByCodePromoAndEstActifTrue(codePromo)
        .orElseThrow(() -> new ExceptionMetier("Code promo invalide ou expiré"));

    if (!promotion.estValide()) {
      throw new ExceptionMetier("Cette promotion n'est plus valide");
    }

    if (promotion.getMontantMinimum() != null &&
        montantOriginal < promotion.getMontantMinimum()) {
      throw new ExceptionMetier("Montant minimum non atteint pour cette promotion");
    }

    double reduction = promotion.calculerReduction(montantOriginal);
    promotion.incrementerUtilisation();
    promotionRepository.save(promotion);

    return reduction;
  }

  /**
   * Convertit une entité Promotion en DTO de réponse
   */
  private ReponsePromotion convertToReponse(Promotion promotion) {
    return new ReponsePromotion(
        promotion.getId(),
        promotion.getTitre(),
        promotion.getDescription(),
        promotion.getCodePromo(),
        promotion.getReductionPourcentage(),
        promotion.getReductionFixe(),
        promotion.getTypeReduction(),
        promotion.getDateDebut(),
        promotion.getDateFin(),
        promotion.getEstActif(),
        promotion.getUtilisationMaximale(),
        promotion.getUtilisationActuelle(),
        promotion.getCategoriesCiblees(),
        promotion.getServicesCibles(),
        promotion.getMontantMinimum(),
        promotion.getImageUrl(),
        promotion.getOrdreAffichage(),
        promotion.getDateCreation(),
        promotion.getCreateurId());
  }
}
