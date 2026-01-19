package malick.devweb.sett_back.core.langues.francais;

public class ValidationMessagesFrancais {

    // ============ CHAMPS OBLIGATOIRES ============

    public static final String TELEPHONE_OBLIGATOIRE = "Le numéro de téléphone est obligatoire";
    public static final String NOM_COMPLET_OBLIGATOIRE = "Le nom complet est obligatoire";
    public static final String EMAIL_OBLIGATOIRE = "L'email est obligatoire";
    public static final String MOT_DE_PASSE_OBLIGATOIRE = "Le mot de passe est obligatoire";
    public static final String LIBELLE_OBLIGATOIRE = "Le libellé est obligatoire";
    public static final String LATITUDE_OBLIGATOIRE = "La latitude est obligatoire";
    public static final String LONGITUDE_OBLIGATOIRE = "La longitude est obligatoire";
    public static final String DETAILS_OBLIGATOIRES = "Les détails sont obligatoires";
    public static final String NOM_SERVICE_OBLIGATOIRE = "Le nom du service est obligatoire";
    public static final String DESCRIPTION_OBLIGATOIRE = "La description est obligatoire";
    public static final String PRIX_OBLIGATOIRE = "Le prix est obligatoire";
    public static final String DATE_RESERVATION_OBLIGATOIRE = "La date de réservation est obligatoire";
    public static final String HEURE_RESERVATION_OBLIGATOIRE = "L'heure de réservation est obligatoire";

    // ============ FORMATS ============

    public static final String EMAIL_INVALIDE = "Format d'email invalide";
    public static final String TELEPHONE_INVALIDE = "Format de numéro invalide";
    public static final String DATE_INVALIDE = "Format de date invalide";
    public static final String MONTANT_INVALIDE = "Montant invalide";

    // ============ LONGUEURS ============

    public static final String NOM_COMPLET_LONGUEUR_MAX = "Le nom complet ne doit pas dépasser 100 caractères";
    public static final String EMAIL_LONGUEUR_MAX = "L'email ne doit pas dépasser 100 caractères";
    public static final String LIBELLE_LONGUEUR_MAX = "Le libellé ne doit pas dépasser 50 caractères";
    public static final String DETAILS_LONGUEUR_MAX = "Les détails ne doivent pas dépasser 500 caractères";
    public static final String VILLE_LONGUEUR_MAX = "La ville ne doit pas dépasser 100 caractères";
    public static final String QUARTIER_LONGUEUR_MAX = "Le quartier ne doit pas dépasser 100 caractères";
    public static final String RUE_LONGUEUR_MAX = "La rue ne doit pas dépasser 200 caractères";
    public static final String INSTRUCTIONS_LONGUEUR_MAX = "Les instructions ne doivent pas dépasser 1000 caractères";
    public static final String DESCRIPTION_LONGUEUR_MAX = "La description ne doit pas dépasser 1000 caractères";
    public static final String NOM_SERVICE_LONGUEUR_MAX = "Le nom du service ne doit pas dépasser 100 caractères";

    // ============ VALEURS ============

    public static final String PRIX_NEGATIF = "Le prix ne peut pas être négatif";
    public static final String QUANTITE_NEGATIVE = "La quantité ne peut pas être négative";
    public static final String NOTE_INVALIDE = "La note doit être entre 1 et 5";

    // ============ CONTRAINTES MÉTIER ============

    public static final String DATE_RESERVATION_PASSEE = "La date de réservation ne peut pas être dans le passé";
    public static final String HEURE_RESERVATION_INVALIDE = "L'heure de réservation doit être entre 08:00 et 18:00";
    public static final String RESERVATION_DEJA_EXISTANTE = "Une réservation existe déjà à cette date et heure";
    public static final String SERVICE_NON_DISPONIBLE = "Ce service n'est pas disponible";
    public static final String AGENT_NON_DISPONIBLE = "Cet agent n'est pas disponible à cette date";
    public static final String PREFERENCES_CONTACT_INVALIDE = "Le format des préférences de contact est invalide (JSON attendu)";
}
