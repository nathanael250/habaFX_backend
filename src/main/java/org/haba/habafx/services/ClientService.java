package org.haba.habafx.services;

import org.haba.habafx.dto.requests.CreateClientRequest;
import org.haba.habafx.dto.requests.UpdateClientRequest;
import org.haba.habafx.dto.responses.ClientResponse;
import org.haba.habafx.entities.Client;
import org.haba.habafx.exceptions.ResourceNotFoundException;
import org.haba.habafx.exceptions.ValidationException;
import org.haba.habafx.repositories.ClientRepository;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@Transactional
public class ClientService {

    private final ClientRepository clientRepository;
    private final ModelMapper modelMapper;

    @Autowired
    public ClientService(ClientRepository clientRepository, ModelMapper modelMapper) {
        this.clientRepository = clientRepository;
        this.modelMapper = modelMapper;
    }

    public ClientResponse createClient(CreateClientRequest request) {
        if (clientRepository.existsByIdTypeAndIdNumber(request.getIdType(), request.getIdNumber())) {
            throw new ValidationException("Client with this ID type and number already exists");
        }

        Client client = modelMapper.map(request, Client.class);
        client = clientRepository.save(client);
        return modelMapper.map(client, ClientResponse.class);
    }

    public ClientResponse getClientById(Integer id) {
        Client client = clientRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Client", id));
        return modelMapper.map(client, ClientResponse.class);
    }

    public List<ClientResponse> getAllClients() {
        return clientRepository.findAll().stream()
                .map(client -> modelMapper.map(client, ClientResponse.class))
                .collect(Collectors.toList());
    }

    public Client getEntityById(Integer id) {
        return clientRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Client", id));
    }

    public ClientResponse updateClient(Integer id, UpdateClientRequest request) {
        Client client = clientRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Client", id));

        // Check if ID type/number combination is being changed and if it conflicts
        if (request.getIdType() != null && request.getIdNumber() != null) {
            if (!client.getIdType().equals(request.getIdType()) || 
                !client.getIdNumber().equals(request.getIdNumber())) {
                if (clientRepository.existsByIdTypeAndIdNumber(request.getIdType(), request.getIdNumber())) {
                    throw new ValidationException("Client with this ID type and number already exists");
                }
            }
        }

        if (request.getFullName() != null) {
            client.setFullName(request.getFullName());
        }
        if (request.getIdType() != null) {
            client.setIdType(request.getIdType());
        }
        if (request.getIdNumber() != null) {
            client.setIdNumber(request.getIdNumber());
        }
        if (request.getPhone() != null) {
            client.setPhone(request.getPhone());
        }
        if (request.getNationality() != null) {
            client.setNationality(request.getNationality());
        }
        if (request.getCreditAllowed() != null) {
            client.setCreditAllowed(request.getCreditAllowed());
        }
        if (request.getCreditLimit() != null) {
            client.setCreditLimit(request.getCreditLimit());
        }
        if (request.getPaymentTermsDays() != null) {
            client.setPaymentTermsDays(request.getPaymentTermsDays());
        }

        client = clientRepository.save(client);
        return modelMapper.map(client, ClientResponse.class);
    }

    public void deleteClient(Integer id) {
        Client client = clientRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Client", id));
        clientRepository.delete(client);
    }
}


