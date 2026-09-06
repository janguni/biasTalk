package com.example.biasTalk.repository.event;

import com.example.biasTalk.domain.event.model.Event;
import org.springframework.data.jpa.repository.JpaRepository;

public interface EventJpaRepository extends JpaRepository<Event, Long> {
}
