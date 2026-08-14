package sn.esmt.mpisi2.eventapp.repository;

import sn.esmt.mpisi2.eventapp.model.Event;
import org.springframework.data.jpa.repository.JpaRepository;

public interface EventRepository extends JpaRepository<Event, Long> {
}
