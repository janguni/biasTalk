package com.example.biasTalk.repository.event;

import com.example.biasTalk.domain.event.model.EventEntry;
import org.springframework.data.jpa.repository.JpaRepository;

public interface EventEntryJpaRepository extends JpaRepository<EventEntry, Long> {

	boolean existsByEventIdAndEmail(Long eventId, String email);
}
