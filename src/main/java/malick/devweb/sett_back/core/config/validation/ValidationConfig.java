package malick.devweb.sett_back.core.config.validation;

import malick.devweb.sett_back.core.config.messages.MessageConfig;

public class ValidationConfig {

    public  static  void db_host_validate(String db_host){
        if (db_host == null || db_host.isBlank() ){
            throw new IllegalStateException(MessageConfig.DB_HOST_EMPTY.getMessage());
        }
    }
    public  static  void db_name_validate(String db_name){
        if (db_name == null || db_name.isBlank() ){
            throw new IllegalStateException(MessageConfig.DB_NAME_EMPTY.getMessage());
        }
    }
}
