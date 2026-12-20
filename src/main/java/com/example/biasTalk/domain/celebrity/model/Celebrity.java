package com.example.biasTalk.domain.celebrity.model;

import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "celebrity")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Celebrity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 20)
    private String name;

    public Celebrity(String name) {
        this.name = name;
    }
}
