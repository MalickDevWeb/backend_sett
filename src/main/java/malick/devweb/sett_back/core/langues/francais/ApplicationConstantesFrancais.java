package malick.devweb.sett_back.core.langues.francais;

public class ApplicationConstantesFrancais {

  // ============ PAGINATION ============

  public static final int PAGE_DEFAUT = 0;
  public static final int TAILLE_PAGE_DEFAUT = 20;
  public static final int TAILLE_PAGE_MAX = 100;
  public static final String TRI_DEFAUT = "dateCreation";
  public static final String DIRECTION_TRI_DEFAUT = "desc";

  // ============ LIMITES D'USAGE ============

  public static final int MAX_ADRESSES_PAR_CLIENT = 10;
  public static final int MAX_RESERVATIONS_PAR_CLIENT_PAR_JOUR = 3;
  public static final int MAX_TENTATIVES_OTP = 3;
  public static final int DUREE_VALIDITE_OTP_MINUTES = 5;
  public static final int DUREE_SESSION_HEURES = 24;

  // ============ VALEURS CALCULÉES ============

  public static final double TAUX_REDUCTION_MAX = 0.5; // 50%
  public static final double NOTE_MIN = 1.0;
  public static final double NOTE_MAX = 5.0;
  public static final int DELAI_ANNULATION_RESERVATION_HEURES = 24;

  // ============ IDENTIFIANTS PAR DÉFAUT ============

  public static final String ID_ADMIN_DEFAUT = "admin-default";
  public static final String NOM_SERVICE_DEFAUT = "Service Standard";
  public static final String DESCRIPTION_DEFAUT = "Description à définir";

  // ============ CHEMINS ET URLS ============

  public static final String CHEMIN_UPLOAD_IMAGES = "/uploads/images/";
  public static final String CHEMIN_UPLOAD_DOCUMENTS = "/uploads/documents/";
  public static final String URL_BASE_API = "/api";
  public static final String URL_SWAGGER = "/swagger-ui.html";

  // ============ CONFIGURATIONS ============

  public static final String ENCODAGE_UTF8 = "UTF-8";
  public static final String FORMAT_DATE = "yyyy-MM-dd";
  public static final String FORMAT_DATE_HEURE = "yyyy-MM-dd HH:mm:ss";
  public static final String ZONE_HORAIRE_DEFAUT = "Africa/Dakar";
}
