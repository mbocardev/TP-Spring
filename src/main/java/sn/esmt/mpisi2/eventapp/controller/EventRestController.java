package sn.esmt.mpisi2.eventapp.controller;

import sn.esmt.mpisi2.eventapp.dto.EventRequest;
import sn.esmt.mpisi2.eventapp.model.Event;
import sn.esmt.mpisi2.eventapp.model.Registration;
import sn.esmt.mpisi2.eventapp.model.User;
import sn.esmt.mpisi2.eventapp.repository.EventRepository;
import sn.esmt.mpisi2.eventapp.repository.RegistrationRepository;
import sn.esmt.mpisi2.eventapp.repository.UserRepository;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * API REST des evenements, protegee par JWT (voir SecurityConfig, chaine "/api/**").
 */
@RestController
@RequestMapping("/api/events")
public class EventRestController {

    private final EventRepository eventRepository;
    private final UserRepository userRepository;
    private final RegistrationRepository registrationRepository;

    public EventRestController(EventRepository eventRepository,
                                UserRepository userRepository,
                                RegistrationRepository registrationRepository) {
        this.eventRepository = eventRepository;
        this.userRepository = userRepository;
        this.registrationRepository = registrationRepository;
    }

    @GetMapping
    public List<Event> listEvents() {
        return eventRepository.findAll();
    }

    @GetMapping("/{id}")
    public ResponseEntity<Event> getEvent(@PathVariable Long id) {
        return eventRepository.findById(id)
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    /** Seul un ADMIN peut creer un evenement. */
    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Event> createEvent(@Valid @RequestBody EventRequest request) {
        Event event = new Event(request.getTitle(), request.getDescription(),
                request.getLocation(), request.getEventDate());
        Event saved = eventRepository.save(event);
        return ResponseEntity.status(HttpStatus.CREATED).body(saved);
    }

    /** Seul un ADMIN peut supprimer un evenement. */
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> deleteEvent(@PathVariable Long id) {
        if (!eventRepository.existsById(id)) {
            return ResponseEntity.notFound().build();
        }
        eventRepository.deleteById(id);
        return ResponseEntity.noContent().build();
    }

    /** Tout utilisateur authentifie (USER ou ADMIN) peut s'inscrire a un evenement. */
    @PostMapping("/{id}/register")
    public ResponseEntity<?> registerToEvent(@PathVariable Long id, Authentication authentication) {
        Event event = eventRepository.findById(id).orElse(null);
        if (event == null) {
            return ResponseEntity.notFound().build();
        }

        User user = userRepository.findByUsername(authentication.getName())
                .orElseThrow(() -> new IllegalStateException("Utilisateur authentifie introuvable en base"));

        if (registrationRepository.existsByEventAndUser(event, user)) {
            return ResponseEntity.status(HttpStatus.CONFLICT).body("Deja inscrit a cet evenement");
        }

        Registration registration = registrationRepository.save(new Registration(event, user));
        return ResponseEntity.status(HttpStatus.CREATED).body(registration);
    }
}
