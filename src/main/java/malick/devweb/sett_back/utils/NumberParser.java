package malick.devweb.sett_back.utils;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.util.Locale;

public class NumberParser {

  private static final DecimalFormatSymbols FRENCH_SYMBOLS = new DecimalFormatSymbols(Locale.FRENCH);
  private static final DecimalFormatSymbols ENGLISH_SYMBOLS = new DecimalFormatSymbols(Locale.ENGLISH);

  public static Double parseFrenchDouble(String numberStr) {
    if (numberStr == null || numberStr.trim().isEmpty()) {
      return null;
    }

    try {
      // Remplace la virgule par un point
      String normalized = numberStr
          .replace(',', '.')
          .replace(" ", "");

      // Supprime les espaces insécables
      normalized = normalized.replace("\u00A0", "");

      return Double.parseDouble(normalized);
    } catch (NumberFormatException e) {
      System.err.println("Erreur de parsing: " + numberStr);
      return null;
    }
  }

  public static String formatFrenchDouble(Double number) {
    if (number == null) {
      return "";
    }

    DecimalFormat df = new DecimalFormat("#0.######", FRENCH_SYMBOLS);
    return df.format(number);
  }

  public static String formatEnglishDouble(Double number) {
    if (number == null) {
      return "";
    }

    DecimalFormat df = new DecimalFormat("#0.######", ENGLISH_SYMBOLS);
    return df.format(number);
  }
}
