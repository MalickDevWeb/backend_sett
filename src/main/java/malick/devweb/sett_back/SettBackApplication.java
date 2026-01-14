package malick.devweb.sett_back;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

import malick.devweb.sett_back.core.config.dotEnv.ChargeDotEnv;


@SpringBootApplication

public class SettBackApplication {

	public static void main(String[] args) {
		ChargeDotEnv.load();
		// Vérification rapide
//		System.out.println("DB_HOST=" + System.getProperty("DB_HOST"));
//		System.out.println("DB_NAME=" + System.getProperty("DB_NAME"));
//		System.out.println("DB_USER=" + System.getProperty("DB_USER"));
//		System.out.println("DB_PASSWORD=" + System.getProperty("DB_PASSWORD"));

		SpringApplication.run(SettBackApplication.class, args);
	}

}
