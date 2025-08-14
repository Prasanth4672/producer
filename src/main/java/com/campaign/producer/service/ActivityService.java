package com.campaign.producer.service;

import com.campaign.producer.model.Activity;

import java.util.List;
import java.util.UUID;

public interface ActivityService {
    Activity create(Activity activity);

    Activity get(UUID id);

    List<Activity> list();

    Activity update(UUID id, Activity activity);

    void delete(UUID id);
}
