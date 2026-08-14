package sn.esmt.mpisi2.eventapp.repository;

import sn.esmt.mpisi2.eventapp.model.Event;
import sn.esmt.mpisi2.eventapp.model.Registration;
import sn.esmt.mpisi2.eventapp.model.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface RegistrationRepository extends JpaRepository<Registration, Long> {
    List<Registration> findByUser(User user);
    List<Registration> findByEvent(Event event);
    Optional<Registration> findByEventAndUser(Event event, User user);
    boolean existsByEventAndUser(Event event, User user);
}
