package org.haba.habafx.services;

import org.haba.habafx.dto.responses.JournalResponse;
import org.haba.habafx.entities.Journal;
import org.haba.habafx.exceptions.BusinessException;
import org.haba.habafx.exceptions.ResourceNotFoundException;
import org.haba.habafx.repositories.JournalRepository;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@Transactional(readOnly = true)
public class JournalService {
    private final JournalRepository journalRepository;
    private final ModelMapper modelMapper;

    @Autowired
    public JournalService(JournalRepository journalRepository, ModelMapper modelMapper) {
        this.journalRepository = journalRepository;
        this.modelMapper = modelMapper;
    }

    public List<JournalResponse> getAllJournals() {
        return journalRepository.findAll().stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    public List<JournalResponse> getActiveJournals() {
        return journalRepository.findByIsActiveTrue().stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    public JournalResponse getJournalByCode(String code) {
        Journal journal = journalRepository.findByCode(code)
                .orElseThrow(() -> new ResourceNotFoundException("Journal with code: " + code));
        return mapToResponse(journal);
    }

    public Journal getJournalEntityByCode(String code) {
        return journalRepository.findByCode(code)
                .orElseThrow(() -> new BusinessException("Journal with code: " + code + " not found"));
    }

    private JournalResponse mapToResponse(Journal journal) {
        return modelMapper.map(journal, JournalResponse.class);
    }
}

