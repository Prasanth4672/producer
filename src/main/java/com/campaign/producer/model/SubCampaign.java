package com.campaign.producer.model;

// src/main/java/com/example/model/SubCampaign.java


import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
@Entity
@Table(name = "sub_campaigns",
        uniqueConstraints = @UniqueConstraint(name="uq_subcampaign_campaign_name", columnNames = {"campaign_id","name"}),
        indexes = {@Index(name="ix_subcampaign_name", columnList="name")})
public class SubCampaign extends Auditable {

    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "campaign_id", nullable = false)
    private Campaign campaign;

    @Column(nullable = false, length = 150)
    private String name;

    @Column(length = 1000)
    private String segment; // audience/segment label

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Status status = Status.DRAFT;

    private LocalDate startDate;
    private LocalDate endDate;

    @OneToMany(mappedBy = "subCampaign", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderColumn(name = "pos")
    private List<Activity> activities = new ArrayList<>();
}

