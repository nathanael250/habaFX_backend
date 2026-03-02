package org.haba.habafx.controllers;

import jakarta.validation.Valid;
import org.haba.habafx.dto.requests.CreateClientRequest;
import org.haba.habafx.dto.requests.UpdateClientRequest;
import org.haba.habafx.dto.responses.ApiResponse;
import org.haba.habafx.dto.responses.ClientResponse;
import org.haba.habafx.services.ClientService;
import org.haba.habafx.services.PermissionCheckService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/clients")
public class ClientController {

    private final ClientService clientService;
    private final PermissionCheckService permissionCheckService;

    @Autowired
    public ClientController(ClientService clientService,
                           PermissionCheckService permissionCheckService) {
        this.clientService = clientService;
        this.permissionCheckService = permissionCheckService;
    }

    @GetMapping
    public ResponseEntity<ApiResponse<List<ClientResponse>>> getAllClients() {
        permissionCheckService.checkPermission("operations:clients:view");
        List<ClientResponse> clients = clientService.getAllClients();
        return ResponseEntity.ok(ApiResponse.success(clients));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<ClientResponse>> getClientById(@PathVariable Integer id) {
        permissionCheckService.checkPermission("operations:clients:view");
        ClientResponse response = clientService.getClientById(id);
        return ResponseEntity.ok(ApiResponse.success(response));
    }

    @PostMapping
    public ResponseEntity<ApiResponse<ClientResponse>> createClient(
            @Valid @RequestBody CreateClientRequest request) {
        permissionCheckService.checkPermission("operations:clients:create");
        ClientResponse response = clientService.createClient(request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Client created successfully", response));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<ClientResponse>> updateClient(
            @PathVariable Integer id,
            @Valid @RequestBody UpdateClientRequest request) {
        permissionCheckService.checkPermission("operations:clients:update");
        ClientResponse response = clientService.updateClient(id, request);
        return ResponseEntity.ok(ApiResponse.success("Client updated successfully", response));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteClient(@PathVariable Integer id) {
        permissionCheckService.checkPermission("operations:clients:delete");
        clientService.deleteClient(id);
        return ResponseEntity.ok(ApiResponse.success("Client deleted successfully", null));
    }
}
