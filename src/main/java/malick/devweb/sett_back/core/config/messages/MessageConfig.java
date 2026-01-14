package malick.devweb.sett_back.core.config.messages;

import lombok.Getter;

@Getter
public enum MessageConfig {

    DB_HOST_EMPTY("BD_HOST n'est pas disponible"),
    DB_NAME_EMPTY("DB_NAME  n'est pas disponible");


    private  final String message;

    MessageConfig(String message){
        this.message=message;
    }

}
