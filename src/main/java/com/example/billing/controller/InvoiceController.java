package com.example.billing.controller;

import com.example.billing.dto.CreateInvoiceRequest;
import com.example.billing.dto.InvoiceDTO;
import com.example.billing.service.InvoiceService;
import jakarta.validation.Valid;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/invoices")
public class InvoiceController {

    private final InvoiceService invoiceService;

    public InvoiceController(InvoiceService invoiceService) {
        this.invoiceService = invoiceService;
    }

    @GetMapping
    public List<InvoiceDTO> list() {
        return invoiceService.list();
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public InvoiceDTO create(@Valid @RequestBody CreateInvoiceRequest req) {
        return invoiceService.create(req);
    }

    @GetMapping("/{id}")
    public InvoiceDTO get(@PathVariable Long id) {
        return invoiceService.get(id);
    }

    // Bonus: search by client and/or date range
    @GetMapping("/search")
    public List<InvoiceDTO> search(
            @RequestParam(required = false) Long clientId,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate start,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate end
    ) {
        return invoiceService.search(clientId, start, end);
    }
}
