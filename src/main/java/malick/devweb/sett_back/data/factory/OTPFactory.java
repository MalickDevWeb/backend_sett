package malick.devweb.sett_back.data.factory;

import com.github.javafaker.Faker;

import malick.devweb.sett_back.entity.OTP;

public class OTPFactory {
  private static final Faker faker = new Faker(new java.util.Locale("fr"));

  public static OTP creerOTPAleatoire(String numeroTelephone) {
    String code = String.format("%06d", faker.number().numberBetween(100000, 999999));

    // Type aléatoire
    String[] types = {"AUTHENTIFICATION", "VERIFICATION", "REINITIALISATION"};
    String typeOtp = types[faker.number().numberBetween(0, types.length)];

    OTP otp = new OTP(numeroTelephone, code, typeOtp);

    return otp;
  }
}
