package com.example.billing.dto;

import java.time.LocalDate;

public record ClientDTO(Long id, String name, String email, String siret, LocalDate createdAt) {}
