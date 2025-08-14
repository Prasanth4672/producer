package com.campaign.producer.service.impl;

import com.campaign.producer.model.Activity;
import com.campaign.producer.repository.ActivityRepository;
import com.campaign.producer.service.ActivityService;
import com.campaign.producer.web.ResourceNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@Transactional
public class ActivityServiceImpl implements ActivityService {

    private final ActivityRepository repository;

    public ActivityServiceImpl(ActivityRepository repository) {
        this.repository = repository;
    }

    @Override
    public Activity create(Activity activity) {
        activity.setId(null);
        return repository.save(activity);
    }

    @Override
    @Transactional(readOnly = true)
    public Activity get(UUID id) {
        return repository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Activity not found: " + id));
    }

    @Override
    @Transactional(readOnly = true)
    public List<Activity> list() {
        return repository.findAll();
    }

    @Override
    public Activity update(UUID id, Activity activity) {
        Activity existing = get(id);
        existing.setName(activity.getName());
        existing.setType(activity.getType());
        existing.setStatus(activity.getStatus());
        existing.setScheduledAt(activity.getScheduledAt());
        existing.setExecutedAt(activity.getExecutedAt());
        existing.setChannelRef(activity.getChannelRef());
        existing.setAttributes(activity.getAttributes());
        return repository.save(existing);
    }

    @Override
    public void delete(UUID id) {
        if (!repository.existsById(id)) {
            throw new ResourceNotFoundException("Activity not found: " + id);
        }
        repository.deleteById(id);
    }
}
