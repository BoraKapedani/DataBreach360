package com.databreach360.auth;

import com.databreach360.auth.dto.ClientSummary;
import com.databreach360.auth.dto.CreateClientRequest;
import com.databreach360.auth.service.ClientAdminService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/v1/admin/clients")
@PreAuthorize("hasAuthority('CLIENTS_MANAGE')")
public class AdminClientController {
    private final ClientAdminService service;

    public AdminClientController(ClientAdminService service) { this.service = service; }

    @GetMapping
    public List<ClientSummary> listClients() { return service.listClients(); }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ClientSummary createClient(@Valid @RequestBody CreateClientRequest request) {
        return service.createClient(request);
    }

    @PatchMapping("/{id}/deactivate")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deactivateClient(@PathVariable Long id) { service.deactivateClient(id); }
}
