package it.unina.BugBoard26_backend_SL.config;

import it.unina.BugBoard26_backend_SL.entity.Tag;
import it.unina.BugBoard26_backend_SL.entity.User;
import it.unina.BugBoard26_backend_SL.entity.enums.Role;
import it.unina.BugBoard26_backend_SL.repository.TagRepository;
import it.unina.BugBoard26_backend_SL.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.util.Arrays;
import java.util.List;

/**
 * Inizializzatore automatico dei dati di base per sviluppo e testing locale.
 * Popola il database vuoto con un account ADMIN predefinito, un utente standard
 * e la palette iniziale dei Tag.
 */
@Component
@Slf4j
@RequiredArgsConstructor
public class DataInitializer implements CommandLineRunner {

    private final UserRepository userRepository;
    private final TagRepository tagRepository;
    private final PasswordEncoder passwordEncoder;

    @Value("${app.seed.admin-password:}")
    private String adminPassword;

    @Value("${app.seed.dev-password:}")
    private String devPassword;

    @Override
    public void run(String... args) {
        seedUsers();
        seedTags();
    }

    private void seedUsers() {
        if (userRepository.count() == 0) {
            if (adminPassword.isBlank() || devPassword.isBlank()) {
                log.warn("Password di seed non configurate (app.seed.admin-password / app.seed.dev-password): inizializzazione utenti saltata.");
                return;
            }

            log.info("Database utenti vuoto: inizializzazione utenti predefiniti in corso...");

            // 1. Account Amministratore
            User admin = User.builder()
                    .email("admin@bugboard26.it")
                    .password(passwordEncoder.encode(adminPassword))
                    .firstName("Admin")
                    .lastName("BugBoard")
                    .role(Role.ADMIN)
                    .build();

            // 2. Account Sviluppatore / Membro del team
            User dev = User.builder()
                    .email("dev@bugboard26.it")
                    .password(passwordEncoder.encode(devPassword))
                    .firstName("Mario")
                    .lastName("Rossi")
                    .role(Role.USER)
                    .build();

            userRepository.saveAll(Arrays.asList(admin, dev));
            log.info("Utenti inizializzati con successo: admin@bugboard26.it, dev@bugboard26.it");
        }
    }

    private void seedTags() {
        if (tagRepository.count() == 0) {
            log.info("Inizializzazione tag predefiniti in corso...");

            List<Tag> initialTags = Arrays.asList(
                    Tag.builder().name("backend").colour("#3b82f6").build(),
                    Tag.builder().name("frontend").colour("#0ea5e9").build(),
                    Tag.builder().name("security").colour("#a855f7").build(),
                    Tag.builder().name("database").colour("#eab308").build(),
                    Tag.builder().name("ui/ux").colour("#ec4899").build(),
                    Tag.builder().name("urgent").colour("#ef4444").build()
            );

            tagRepository.saveAll(initialTags);
            log.info("Tag inizializzati con successo.");
        }
    }
}

