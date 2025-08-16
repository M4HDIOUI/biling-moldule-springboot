package com.example.billing.service;

import com.example.billing.dto.ClientDTO;
import com.example.billing.dto.CreateClientRequest;
import com.example.billing.model.Client;
import com.example.billing.repository.ClientRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
public class ClientService {

    private final ClientRepository clientRepository;

    public ClientService(ClientRepository clientRepository) {
        this.clientRepository = clientRepository;
    }

    public List<ClientDTO> list() {
        return clientRepository.findAll().stream()
                .map(c -> new ClientDTO(c.getId(), c.getName(), c.getEmail(), c.getSiret(), c.getCreatedAt()))
                .toList();
    }

    public ClientDTO create(CreateClientRequest req) {
        if (clientRepository.existsByEmail(req.email())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Email already in use");
        }
        if (clientRepository.existsBySiret(req.siret())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "SIRET already in use");
        }
        Client c = new Client(req.name(), req.email(), req.siret());
        Client saved = clientRepository.save(c);
        return new ClientDTO(saved.getId(), saved.getName(), saved.getEmail(), saved.getSiret(), saved.getCreatedAt());
    }

    public Client getByIdOr404(Long id) {
        return clientRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Client not found"));
    }

    public ClientDTO get(Long id) {
        Client c = getByIdOr404(id);
        return new ClientDTO(c.getId(), c.getName(), c.getEmail(), c.getSiret(), c.getCreatedAt());
    }
}
