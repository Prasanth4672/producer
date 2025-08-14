package com.campaign.producer.service.impl;

import com.campaign.producer.model.SubCampaign;
import com.campaign.producer.repository.SubCampaignRepository;
import com.campaign.producer.service.SubCampaignService;
import com.campaign.producer.web.ResourceNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@Transactional
public class SubCampaignServiceImpl implements SubCampaignService {

    private final SubCampaignRepository repository;

    public SubCampaignServiceImpl(SubCampaignRepository repository) {
        this.repository = repository;
    }

    @Override
    public SubCampaign create(SubCampaign subCampaign) {
        subCampaign.setId(null);
        return repository.save(subCampaign);
    }

    @Override
    @Transactional(readOnly = true)
    public SubCampaign get(UUID id) {
        return repository.findById(id).orElseThrow(() -> new ResourceNotFoundException("SubCampaign not found: " + id));
    }

    @Override
    @Transactional(readOnly = true)
    public List<SubCampaign> list() {
        return repository.findAll();
    }

    @Override
    public SubCampaign update(UUID id, SubCampaign subCampaign) {
        SubCampaign existing = get(id);
        existing.setName(subCampaign.getName());
        existing.setSegment(subCampaign.getSegment());
        existing.setStatus(subCampaign.getStatus());
        existing.setStartDate(subCampaign.getStartDate());
        existing.setEndDate(subCampaign.getEndDate());
        return repository.save(existing);
    }

    @Override
    public void delete(UUID id) {
        if (!repository.existsById(id)) {
            throw new ResourceNotFoundException("SubCampaign not found: " + id);
        }
        repository.deleteById(id);
    }
}
