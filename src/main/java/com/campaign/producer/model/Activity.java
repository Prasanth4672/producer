package com.campaign.producer.model;
// src/main/java/com/example/model/Activity.java


import jakarta.persistence.*;
import lombok.*;

import java.time.Instant;
import java.util.HashMap;
import java.util.Map;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
@Entity
@Table(name = "activities",
        indexes = {
                @Index(name="ix_activity_type", columnList="type"),
                @Index(name="ix_activity_status", columnList="status")
        })
public class Activity extends Auditable {

    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "sub_campaign_id", nullable = false)
    private SubCampaign subCampaign;

    @Column(nullable = false, length = 150)
    private String name;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private ActivityType type;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private ActivityStatus status = ActivityStatus.DRAFT;

    private Instant scheduledAt;   // when to run
    private Instant executedAt;    // when it actually ran

    @Column(length = 200)
    private String channelRef;     // e.g., templateId, contentId, webhook URL id

    // Flexible key-value config per activity (no separate table needed)
    @ElementCollection(fetch = FetchType.LAZY)
    @CollectionTable(name = "activity_attributes", joinColumns = @JoinColumn(name = "activity_id"))
    @MapKeyColumn(name = "attr_key")
    @Column(name = "attr_value", length = 2000)
    private Map<String, String> attributes = new HashMap<>();
}

