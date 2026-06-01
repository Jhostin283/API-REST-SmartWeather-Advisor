package com.smartweather.advisor;

import com.smartweather.advisor.infrastructure.config.OpenWeatherMapProperties;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.EnableConfigurationProperties;

@SpringBootApplication
@EnableConfigurationProperties(OpenWeatherMapProperties.class)
public class SmartWeatherAdvisorApplication {

    public static void main(String[] args) {
        SpringApplication.run(SmartWeatherAdvisorApplication.class, args);
    }
}
