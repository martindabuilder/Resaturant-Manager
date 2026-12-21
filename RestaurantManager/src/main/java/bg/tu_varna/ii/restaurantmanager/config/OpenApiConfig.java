package bg.tu_varna.ii.restaurantmanager.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI restaurantManagerOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("Restaurant Manager API")
                        .description("REST API за управление на ресторант, " + "потребители, резервации, маси, " + "поръчки и меню.")
                        .version("1.0.0")
                );
    }
}
