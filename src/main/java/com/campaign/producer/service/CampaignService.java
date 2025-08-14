package com.campaign.producer.service;

import com.campaign.producer.model.Campaign;

import java.util.List;
import java.util.UUID;

public interface CampaignService {
    Campaign create(Campaign campaign);

    Campaign get(UUID id);

    List<Campaign> list();

    Campaign update(UUID id, Campaign campaign);

    void delete(UUID id);
}
