package com.databreach360.auth.service;

import com.databreach360.auth.dto.ClientSummary;
import com.databreach360.auth.dto.CreateClientRequest;
import com.databreach360.domain.entity.Client;
import com.databreach360.repository.ClientRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import java.util.Locale;
import java.util.List;

@Service
public class ClientAdminService {
    private final ClientRepository clients;

    public ClientAdminService(ClientRepository clients) { this.clients = clients; }

    @Transactional(readOnly = true)
    public List<ClientSummary> listClients() {
        return clients.findAllByOrderByNameAsc().stream().map(ClientSummary::from).toList();
    }

    @Transactional
    public ClientSummary createClient(CreateClientRequest request) {
        String code = request.code().trim().toUpperCase(Locale.ROOT);
        if (clients.existsByCodeIgnoreCase(code)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "A client with this code already exists.");
        }
        String email = request.contactEmail() == null || request.contactEmail().isBlank()
            ? null : request.contactEmail().trim().toLowerCase(Locale.ROOT);
        Client client = new Client(code, request.name().trim(), email);
        return ClientSummary.from(clients.save(client));
    }

    @Transactional
    public void deactivateClient(Long id) {
        Client client = clients.findById(id)
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Client not found."));
        client.deactivate();
    }
}
