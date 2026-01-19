package malick.devweb.sett_back.core.langues.francais;

public class ConstantesGeneralesFrancais {

  // ============ VALEURS PAR DÉFAUT ============

  public static final String LANGUE_DEFAUT = "fr";
  public static final Boolean NOTIFICATIONS_DEFAUT = true;
  public static final Boolean EST_PRINCIPALE_DEFAUT = false;
  public static final Boolean ACTIF_DEFAUT = true;
  public static final Boolean VERIFIE_DEFAUT = false;
  public static final Double NOTE_DEFAUT = 0.0;
  public static final Integer RESERVATIONS_DEFAUT = 0;
  public static final Double DEPENSE_DEFAUT = 0.0;

  // ============ LIMITES ============

  public static final int LONGUEUR_MIN_NOM_COMPLET = 2;
  public static final int LONGUEUR_MAX_NOM_COMPLET = 100;
  public static final int LONGUEUR_MAX_EMAIL = 100;
  public static final int LONGUEUR_MAX_TELEPHONE = 15;
  public static final int LONGUEUR_MIN_TELEPHONE = 9;
  public static final int LONGUEUR_MAX_LIBELLE = 50;
  public static final int LONGUEUR_MAX_DETAILS = 500;
  public static final int LONGUEUR_MAX_VILLE = 100;
  public static final int LONGUEUR_MAX_QUARTIER = 100;
  public static final int LONGUEUR_MAX_RUE = 200;
  public static final int LONGUEUR_MAX_INSTRUCTIONS = 1000;
  public static final int LONGUEUR_MAX_DESCRIPTION = 1000;
  public static final int LONGUEUR_MAX_NOM_SERVICE = 100;

  // ============ PATTERNS DE VALIDATION ============

  public static final String PATTERN_TELEPHONE = "^\\+221[0-9]{9}$";
  public static final String PATTERN_TELEPHONE_SANS_INDICATIF = "^[0-9]{9}$";
  public static final String PATTERN_EMAIL = "^[a-zA-Z0-9._%+-]+@[a-zA-Z0-9.-]+\\.[a-zA-Z]{2,}$";

  // ============ CODES HTTP ============

  public static final int CODE_SUCCES = 200;
  public static final int CODE_CREATION = 201;
  public static final int CODE_SANS_CONTENU = 204;
  public static final int CODE_MAUVAISE_REQUETE = 400;
  public static final int CODE_NON_AUTORISE = 401;
  public static final int CODE_INTERDIT = 403;
  public static final int CODE_NON_TROUVE = 404;
  public static final int CODE_CONFLIT = 409;
  public static final int CODE_ERREUR_SERVEUR = 500;

  // ============ ROLES ============

  public static final String ROLE_ADMIN = "ADMIN";
  public static final String ROLE_AGENT = "AGENT";
  public static final String ROLE_CLIENT = "CLIENT";

  // ============ STATUTS ============

  public static final String STATUT_ACTIF = "ACTIF";
  public static final String STATUT_INACTIF = "INACTIF";
  public static final String STATUT_EN_ATTENTE = "EN_ATTENTE";
  public static final String STATUT_CONFIRME = "CONFIRME";
  public static final String STATUT_ANNULE = "ANNULE";
  public static final String STATUT_TERMINE = "TERMINE";

  // ============ TYPES ============

  public static final String TYPE_UTILISATEUR_CLIENT = "CLIENT";
  public static final String TYPE_UTILISATEUR_AGENT = "AGENT";
  public static final String TYPE_UTILISATEUR_ADMIN = "ADMIN";
}
