package com.campaign.producer.service.impl;

import com.campaign.producer.model.Program;
import com.campaign.producer.repository.ProgramRepository;
import com.campaign.producer.service.ProgramService;
import com.campaign.producer.web.ResourceNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@Transactional
public class ProgramServiceImpl implements ProgramService {

    private final ProgramRepository repository;

    public ProgramServiceImpl(ProgramRepository repository) {
        this.repository = repository;
    }

    @Override
    public Program create(Program program) {
        program.setId(null);
        return repository.save(program);
    }

    @Override
    @Transactional(readOnly = true)
    public Program get(UUID id) {
        return repository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Program not found: " + id));
    }

    @Override
    @Transactional(readOnly = true)
    public List<Program> list() {
        return repository.findAll();
    }

    @Override
    public Program update(UUID id, Program program) {
        Program existing = get(id);
        existing.setName(program.getName());
        existing.setDescription(program.getDescription());
        existing.setStatus(program.getStatus());
        existing.setStartDate(program.getStartDate());
        existing.setEndDate(program.getEndDate());
        return repository.save(existing);
    }

    @Override
    public void delete(UUID id) {
        if (!repository.existsById(id)) {
            throw new ResourceNotFoundException("Program not found: " + id);
        }
        repository.deleteById(id);
    }
}
