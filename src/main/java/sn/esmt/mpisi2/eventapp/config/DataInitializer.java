package sn.esmt.mpisi2.eventapp.config;

import sn.esmt.mpisi2.eventapp.model.Event;
import sn.esmt.mpisi2.eventapp.model.Role;
import sn.esmt.mpisi2.eventapp.model.User;
import sn.esmt.mpisi2.eventapp.repository.EventRepository;
import sn.esmt.mpisi2.eventapp.repository.UserRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

/**
 * Initialise la base de donnees au demarrage avec les 2 utilisateurs demandes
 * par l'enonce du TP :
 *   - Souleymane (role USER)
 *   - Najad      (role ADMIN)
 * ainsi que quelques evenements d'exemple pour faciliter les tests.
 *
 * NB : les mots de passe ci-dessous sont volontairement simples pour les besoins
 * du TP / des captures d'ecran de test. Ne jamais faire cela en production.
 */
@Component
public class DataInitializer implements CommandLineRunner {

    private final UserRepository userRepository;
    private final EventRepository eventRepository;
    private final PasswordEncoder passwordEncoder;

    public DataInitializer(UserRepository userRepository,
                            EventRepository eventRepository,
                            PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.eventRepository = eventRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(String... args) {
        createUserIfNotExists("Souleymane", "souleymane123", Role.USER);
        createUserIfNotExists("Najad", "najad123", Role.ADMIN);

        if (eventRepository.count() == 0) {
            eventRepository.save(new Event(
                    "Conference Spring Boot",
                    "Introduction aux bonnes pratiques Spring Boot et securite applicative.",
                    "ESMT Dakar - Amphi A",
                    LocalDateTime.now().plusDays(7)));

            eventRepository.save(new Event(
                    "Hackathon MPISI2",
                    "Hackathon de 24h autour des applications web securisees.",
                    "ESMT Dakar - Salle Informatique",
                    LocalDateTime.now().plusDays(14)));
        }
    }

    private void createUserIfNotExists(String username, String rawPassword, Role role) {
        if (!userRepository.existsByUsername(username)) {
            User user = new User(username, passwordEncoder.encode(rawPassword), role);
            userRepository.save(user);
            System.out.println("Utilisateur cree : " + username + " / " + rawPassword + " (" + role + ")");
        }
    }
}
