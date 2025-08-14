package com.campaign.producer.model;
// src/main/java/com/example/model/Campaign.java

import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
@Entity
@Table(name = "campaigns",
        uniqueConstraints = @UniqueConstraint(name="uq_campaign_program_name", columnNames = {"program_id","name"}),
        indexes = {@Index(name="ix_campaign_name", columnList="name")})
public class Campaign extends Auditable {

    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "program_id", nullable = false)
    private Program program;

    @Column(nullable = false, length = 150)
    private String name;

    @Column(length = 1000)
    private String objective;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Status status = Status.DRAFT;

    private LocalDate startDate;
    private LocalDate endDate;

    @Column(precision = 18, scale = 2)
    private BigDecimal budget;

    @OneToMany(mappedBy = "campaign", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderColumn(name = "pos")
    private List<SubCampaign> subCampaigns = new ArrayList<>();
}

