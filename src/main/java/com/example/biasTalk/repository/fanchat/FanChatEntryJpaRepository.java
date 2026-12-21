package com.example.biasTalk.repository.fanchat;

import com.example.biasTalk.domain.fanchat.model.FanChatEntry;
import org.springframework.data.jpa.repository.JpaRepository;

public interface FanChatEntryJpaRepository extends JpaRepository<FanChatEntry, Long> {

	boolean existsByFanChatInfoIdAndEmail(Long fanChatId, String email);
}
