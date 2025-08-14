package com.campaign.producer.service.impl;

import com.campaign.producer.model.Campaign;
import com.campaign.producer.repository.CampaignRepository;
import com.campaign.producer.service.CampaignService;
import com.campaign.producer.web.ResourceNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@Transactional
public class CampaignServiceImpl implements CampaignService {

    private final CampaignRepository repository;

    public CampaignServiceImpl(CampaignRepository repository) {
        this.repository = repository;
    }

    @Override
    public Campaign create(Campaign campaign) {
        campaign.setId(null);
        return repository.save(campaign);
    }

    @Override
    @Transactional(readOnly = true)
    public Campaign get(UUID id) {
        return repository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Campaign not found: " + id));
    }

    @Override
    @Transactional(readOnly = true)
    public List<Campaign> list() {
        return repository.findAll();
    }

    @Override
    public Campaign update(UUID id, Campaign campaign) {
        Campaign existing = get(id);
        existing.setName(campaign.getName());
        existing.setObjective(campaign.getObjective());
        existing.setStatus(campaign.getStatus());
        existing.setStartDate(campaign.getStartDate());
        existing.setEndDate(campaign.getEndDate());
        existing.setBudget(campaign.getBudget());
        return repository.save(existing);
    }

    @Override
    public void delete(UUID id) {
        if (!repository.existsById(id)) {
            throw new ResourceNotFoundException("Campaign not found: " + id);
        }
        repository.deleteById(id);
    }
}
