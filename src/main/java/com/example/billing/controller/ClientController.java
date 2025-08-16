package com.example.billing.controller;

import com.example.billing.dto.ClientDTO;
import com.example.billing.dto.CreateClientRequest;
import com.example.billing.service.ClientService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/clients")
public class ClientController {

    private final ClientService clientService;

    public ClientController(ClientService clientService) {
        this.clientService = clientService;
    }

    @GetMapping
    public List<ClientDTO> list() {
        return clientService.list();
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ClientDTO create(@Valid @RequestBody CreateClientRequest req) {
        return clientService.create(req);
    }

    @GetMapping("/{id}")
    public ClientDTO get(@PathVariable Long id) {
        return clientService.get(id);
    }
}
