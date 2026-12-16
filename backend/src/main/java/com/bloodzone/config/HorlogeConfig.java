package com.bloodzone.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.time.Clock;
import java.time.ZoneId;

/** Les serveurs tournent en UTC : toutes les dates métier passent par cette horloge, à l'heure du pays. */
@Configuration
public class HorlogeConfig {

    @Bean
    public Clock horloge(@Value("${app.fuseau-horaire}") String fuseau) {
        return Clock.system(ZoneId.of(fuseau));
    }
}
