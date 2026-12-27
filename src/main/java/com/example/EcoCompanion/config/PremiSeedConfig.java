package com.example.EcoCompanion.config;

import com.example.EcoCompanion.entity.Premio;
import com.example.EcoCompanion.repository.PremioRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

@Configuration
public class PremiSeedConfig {

    @Bean
    CommandLineRunner seedPremi(PremioRepository premioRepository) {
        return args -> {
            if (premioRepository.count() > 0) {
                return;
            }
            premioRepository.saveAll(List.of(
                    new Premio("Borraccia in acciaio", "Borraccia riutilizzabile da 750 ml", 100, 20),
                    new Premio("Buono spesa 5 euro", "Buono da usare in negozi convenzionati", 250, 10),
                    new Premio("Pianta da balcone", "Pianta aromatica in vaso", 150, 15),
                    new Premio("Biglietto trasporto pubblico", "Abbonamento giornaliero ai mezzi pubblici", 200, 30),
                    new Premio("Kit risparmio energetico", "Lampadine LED e multipresa con interruttore", 400, 5)
            ));
        };
    }
}
