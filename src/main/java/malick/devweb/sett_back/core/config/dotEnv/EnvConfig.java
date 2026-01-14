//package malick.devweb.sett_back.config;
//
//import jakarta.annotation.PostConstruct;
//import malick.devweb.sett_back.validation.ValidationConfig;
//import org.springframework.beans.factory.annotation.Value;
//import org.springframework.context.annotation.Configuration;
//
//@Configuration
//public class EnvConfig {
//    @Value("${DB_HOST}")
//    private String db_host;
//
//    @Value("${DB_PORT}")
//    private int port;
//
//    @Value("${DB_NAME}")
//    private  String db_name;
//
//    @Value("${DB_PASSWORD}")
//    private  String db_password;
//
//    @Value("${DB_USER}")
//    private String db_username;
//
//
//@PostConstruct
//public void validEnv(){
//    ValidationConfig.db_host_validate(db_host);
//    ValidationConfig.db_name_validate(db_name);
//
//}
//
//public  String getMessage(){
//    return db_host;
//}
//
//
//}
