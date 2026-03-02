package org.haba.habafx.services;

import org.haba.habafx.dto.requests.CreateDrawerRequest;
import org.haba.habafx.dto.requests.UpdateDrawerRequest;
import org.haba.habafx.dto.responses.DrawerResponse;
import org.haba.habafx.entities.Drawer;
import org.haba.habafx.exceptions.BusinessException;
import org.haba.habafx.exceptions.ResourceNotFoundException;
import org.haba.habafx.exceptions.ValidationException;
import org.haba.habafx.repositories.DrawerRepository;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@Transactional
public class DrawerService {

    private final DrawerRepository drawerRepository;
    private final ModelMapper modelMapper;

    @Autowired
    public DrawerService(DrawerRepository drawerRepository, ModelMapper modelMapper) {
        this.drawerRepository = drawerRepository;
        this.modelMapper = modelMapper;
    }

    /**
     * Get all drawers.
     */
    public List<DrawerResponse> getAllDrawers() {
        return drawerRepository.findAll().stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    /**
     * Get all active drawers.
     */
    public List<DrawerResponse> getActiveDrawers() {
        return drawerRepository.findByIsActive(true).stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    /**
     * Get drawer by ID.
     */
    public DrawerResponse getDrawerById(Integer id) {
        Drawer drawer = drawerRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Drawer", id));
        return mapToResponse(drawer);
    }

    /**
     * Get drawer by code.
     */
    public DrawerResponse getDrawerByCode(String code) {
        Drawer drawer = drawerRepository.findByCode(code)
                .orElseThrow(() -> new ResourceNotFoundException("Drawer with code: " + code));
        return mapToResponse(drawer);
    }

    /**
     * Create a new drawer.
     */
    public DrawerResponse createDrawer(CreateDrawerRequest request) {
        // Check if code already exists
        if (drawerRepository.existsByCode(request.getCode())) {
            throw new ValidationException("Drawer with code '" + request.getCode() + "' already exists");
        }

        Drawer drawer = modelMapper.map(request, Drawer.class);
        if (drawer.getIsActive() == null) {
            drawer.setIsActive(true);
        }
        drawer = drawerRepository.save(drawer);
        return mapToResponse(drawer);
    }

    /**
     * Update an existing drawer.
     */
    public DrawerResponse updateDrawer(Integer id, UpdateDrawerRequest request) {
        Drawer drawer = drawerRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Drawer", id));

        // Check if code is being changed and if new code already exists
        if (request.getCode() != null && !request.getCode().equals(drawer.getCode())) {
            if (drawerRepository.existsByCodeAndIdNot(request.getCode(), id)) {
                throw new ValidationException("Drawer with code '" + request.getCode() + "' already exists");
            }
            drawer.setCode(request.getCode());
        }

        // Update fields if provided
        if (request.getName() != null) {
            drawer.setName(request.getName());
        }
        if (request.getLocation() != null) {
            drawer.setLocation(request.getLocation());
        }
        if (request.getDescription() != null) {
            drawer.setDescription(request.getDescription());
        }
        if (request.getIsActive() != null) {
            drawer.setIsActive(request.getIsActive());
        }

        drawer = drawerRepository.save(drawer);
        return mapToResponse(drawer);
    }

    /**
     * Delete a drawer.
     */
    public void deleteDrawer(Integer id) {
        Drawer drawer = drawerRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Drawer", id));

        // Check if drawer has active cash drawer sessions
        if (drawer.getCashDrawers() != null && !drawer.getCashDrawers().isEmpty()) {
            long activeSessions = drawer.getCashDrawers().stream()
                    .filter(cd -> cd.getStatus().toString().equals("OPEN"))
                    .count();
            if (activeSessions > 0) {
                throw new BusinessException("Cannot delete drawer: " + activeSessions + " active cash drawer session(s) exist");
            }
        }

        drawerRepository.delete(drawer);
    }

    /**
     * Map Drawer entity to DrawerResponse DTO.
     */
    private DrawerResponse mapToResponse(Drawer drawer) {
        return modelMapper.map(drawer, DrawerResponse.class);
    }
}
