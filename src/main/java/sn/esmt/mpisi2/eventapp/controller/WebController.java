package sn.esmt.mpisi2.eventapp.controller;

import sn.esmt.mpisi2.eventapp.model.Event;
import sn.esmt.mpisi2.eventapp.model.Registration;
import sn.esmt.mpisi2.eventapp.model.User;
import sn.esmt.mpisi2.eventapp.repository.EventRepository;
import sn.esmt.mpisi2.eventapp.repository.RegistrationRepository;
import sn.esmt.mpisi2.eventapp.repository.UserRepository;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

/**
 * Controleur Web (vues Thymeleaf), protege par authentification HTTP Basic
 * (voir SecurityConfig, chaine par defaut).
 */
@Controller
public class WebController {

    private final EventRepository eventRepository;
    private final UserRepository userRepository;
    private final RegistrationRepository registrationRepository;

    public WebController(EventRepository eventRepository,
                          UserRepository userRepository,
                          RegistrationRepository registrationRepository) {
        this.eventRepository = eventRepository;
        this.userRepository = userRepository;
        this.registrationRepository = registrationRepository;
    }

    @GetMapping("/")
    public String home() {
        return "redirect:/events";
    }

    @GetMapping("/events")
    public String listEvents(Model model, Authentication authentication) {
        List<Event> events = eventRepository.findAll();
        User currentUser = userRepository.findByUsername(authentication.getName()).orElse(null);

        model.addAttribute("events", events);
        model.addAttribute("currentUser", currentUser);
        model.addAttribute("isAdmin", authentication.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN")));
        return "events";
    }

    @GetMapping("/events/{id}")
    public String eventDetails(@PathVariable Long id, Model model, Authentication authentication) {
        Event event = eventRepository.findById(id).orElseThrow();
        User currentUser = userRepository.findByUsername(authentication.getName()).orElseThrow();
        boolean alreadyRegistered = registrationRepository.existsByEventAndUser(event, currentUser);

        model.addAttribute("event", event);
        model.addAttribute("alreadyRegistered", alreadyRegistered);
        model.addAttribute("registrations", registrationRepository.findByEvent(event));
        return "event-details";
    }

    @PostMapping("/events/{id}/register")
    public String registerToEvent(@PathVariable Long id, Authentication authentication) {
        Event event = eventRepository.findById(id).orElseThrow();
        User currentUser = userRepository.findByUsername(authentication.getName()).orElseThrow();

        if (!registrationRepository.existsByEventAndUser(event, currentUser)) {
            registrationRepository.save(new Registration(event, currentUser));
        }
        return "redirect:/events/" + id;
    }

    /** Formulaire de creation - reserve a ROLE_ADMIN (voir SecurityConfig). */
    @GetMapping("/events/new")
    public String newEventForm(Model model) {
        model.addAttribute("event", new Event());
        return "event-form";
    }

    @PostMapping("/events/create")
    public String createEvent(@RequestParam String title,
                               @RequestParam String description,
                               @RequestParam String location,
                               @RequestParam String eventDate) {
        LocalDateTime parsedDate = LocalDateTime.parse(eventDate, DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm"));
        eventRepository.save(new Event(title, description, location, parsedDate));
        return "redirect:/events";
    }

    /** Suppression - reservee a ROLE_ADMIN (voir SecurityConfig). */
    @PostMapping("/events/{id}/delete")
    public String deleteEvent(@PathVariable Long id) {
        eventRepository.deleteById(id);
        return "redirect:/events";
    }
}
