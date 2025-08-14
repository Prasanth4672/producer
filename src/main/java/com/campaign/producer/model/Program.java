package com.campaign.producer.model;
// src/main/java/com/example/model/Program.java


import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
@Entity
@Table(name = "programs",
        indexes = {@Index(name="ix_program_name", columnList="name")})
public class Program extends Auditable {

    @Column(nullable = false, length = 150)
    private String name;

    @Column(length = 1000)
    private String description;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Status status = Status.DRAFT;

    private LocalDate startDate;
    private LocalDate endDate;

    @OneToMany(mappedBy = "program", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderColumn(name = "pos")
    private List<Campaign> campaigns = new ArrayList<>();
}

