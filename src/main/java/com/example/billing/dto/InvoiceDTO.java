package com.example.billing.dto;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public record InvoiceDTO(
        Long id,
        Long clientId,
        LocalDate date,
        List<InvoiceLineDTO> lines,
        BigDecimal totalHt,
        BigDecimal totalTva,
        BigDecimal totalTtc
) {}
