package com.campaign.producer.service;

import com.campaign.producer.model.Program;

import java.util.List;
import java.util.UUID;

public interface ProgramService {
    Program create(Program program);

    Program get(UUID id);

    List<Program> list();

    Program update(UUID id, Program program);

    void delete(UUID id);
}
