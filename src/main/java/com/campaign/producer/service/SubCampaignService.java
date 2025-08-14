package com.campaign.producer.service;

import com.campaign.producer.model.SubCampaign;

import java.util.List;
import java.util.UUID;

public interface SubCampaignService {
    SubCampaign create(SubCampaign subCampaign);

    SubCampaign get(UUID id);

    List<SubCampaign> list();

    SubCampaign update(UUID id, SubCampaign subCampaign);

    void delete(UUID id);
}
