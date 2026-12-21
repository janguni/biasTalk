package com.example.biasTalk.repository.fanchat;

import com.example.biasTalk.domain.fanchat.model.FanChatInfo;
import org.springframework.data.jpa.repository.JpaRepository;

public interface FanChatInfoJpaRepository extends JpaRepository<FanChatInfo, Long> {
}
