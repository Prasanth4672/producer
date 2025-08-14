package com.campaign.producer.repository;

import com.campaign.producer.model.SubCampaign;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface SubCampaignRepository extends JpaRepository<SubCampaign, UUID> {
}
