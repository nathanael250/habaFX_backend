package org.haba.habafx.services;

import org.haba.habafx.dto.requests.CashMovementRequest;
import org.haba.habafx.dto.responses.CashMovementResponse;
import org.haba.habafx.entities.CashDrawer;
import org.haba.habafx.entities.CashMovement;
import org.haba.habafx.entities.User;
import org.haba.habafx.exceptions.DrawerNotOpenException;
import org.haba.habafx.exceptions.ResourceNotFoundException;
import org.haba.habafx.repositories.CashDrawerRepository;
import org.haba.habafx.repositories.CashMovementRepository;
import org.haba.habafx.repositories.UserRepository;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@Transactional
public class CashMovementService {

    private final CashMovementRepository cashMovementRepository;
    private final CashDrawerRepository cashDrawerRepository;
    private final UserRepository userRepository;
    private final ModelMapper modelMapper;

    @Autowired
    public CashMovementService(CashMovementRepository cashMovementRepository,
                              CashDrawerRepository cashDrawerRepository,
                              UserRepository userRepository,
                              ModelMapper modelMapper) {
        this.cashMovementRepository = cashMovementRepository;
        this.cashDrawerRepository = cashDrawerRepository;
        this.userRepository = userRepository;
        this.modelMapper = modelMapper;
    }

    public CashMovementResponse createCashMovement(CashMovementRequest request, Integer createdById) {
        CashDrawer drawer = cashDrawerRepository.findById(request.getDrawerId())
                .orElseThrow(() -> new ResourceNotFoundException("CashDrawer", request.getDrawerId()));

        if (drawer.getStatus() != org.haba.habafx.enums.DrawerStatus.OPEN) {
            throw new DrawerNotOpenException();
        }

        User createdBy = userRepository.findById(createdById)
                .orElseThrow(() -> new ResourceNotFoundException("User", createdById));

        CashMovement movement = modelMapper.map(request, CashMovement.class);
        movement.setDrawer(drawer);
        movement.setCreatedBy(createdBy);

        if (request.getReferenceType() == null) {
            movement.setReferenceType("MANUAL");
        }

        movement = cashMovementRepository.save(movement);
        return mapToResponse(movement);
    }

    public CashMovementResponse getCashMovementById(Integer id) {
        CashMovement movement = cashMovementRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("CashMovement", id));
        return mapToResponse(movement);
    }

    public List<CashMovementResponse> getDrawerMovements(Integer drawerId) {
        CashDrawer drawer = cashDrawerRepository.findById(drawerId)
                .orElseThrow(() -> new ResourceNotFoundException("CashDrawer", drawerId));
        return cashMovementRepository.findByDrawer(drawer).stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    private CashMovementResponse mapToResponse(CashMovement movement) {
        CashMovementResponse response = modelMapper.map(movement, CashMovementResponse.class);
        response.setDrawerId(movement.getDrawer().getId());
        response.setCreatedById(movement.getCreatedBy().getId());
        response.setCreatedByName(movement.getCreatedBy().getName());
        return response;
    }
}


