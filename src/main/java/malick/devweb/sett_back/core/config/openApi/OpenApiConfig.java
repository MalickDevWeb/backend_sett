package malick.devweb.sett_back.core.config.openApi;
import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.info.Info;
import org.springframework.context.annotation.Configuration;

@Configuration
@OpenAPIDefinition(
        info = @Info(
                title = "API SEET",
                version = "1.0.0",
                description = "API pour l'application de SEET pour le systeme de netoiyage"
        )
)
public class  OpenApiConfig{
}
