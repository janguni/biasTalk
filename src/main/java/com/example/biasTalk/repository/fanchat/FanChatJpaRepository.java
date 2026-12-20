package com.example.biasTalk.repository.fanchat;

import com.example.biasTalk.domain.fanchat.model.FanChat;
import org.springframework.data.jpa.repository.JpaRepository;

public interface FanChatJpaRepository extends JpaRepository<FanChat, Long> {
}
