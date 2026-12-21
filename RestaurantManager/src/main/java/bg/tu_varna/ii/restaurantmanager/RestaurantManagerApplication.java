package bg.tu_varna.ii.restaurantmanager;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class RestaurantManagerApplication {

    public static void main(String[] args) {
        SpringApplication.run(RestaurantManagerApplication.class, args);
    }

}
