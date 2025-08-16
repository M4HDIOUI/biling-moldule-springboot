package com.example.billing.service;

import com.example.billing.dto.*;
import com.example.billing.model.Client;
import com.example.billing.model.Invoice;
import com.example.billing.model.InvoiceLine;
import com.example.billing.model.VatRate;
import com.example.billing.repository.InvoiceRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Service
public class InvoiceService {

    private final InvoiceRepository invoiceRepository;
    private final ClientService clientService;

    public InvoiceService(InvoiceRepository invoiceRepository, ClientService clientService) {
        this.invoiceRepository = invoiceRepository;
        this.clientService = clientService;
    }

    public List<InvoiceDTO> list() {
        return invoiceRepository.findAll().stream().map(this::toDTO).toList();
    }

    public InvoiceDTO create(CreateInvoiceRequest req) {
        if (req.lines() == null || req.lines().isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invoice must have at least one line");
        }

        Client client = clientService.getByIdOr404(req.clientId());
        Invoice invoice = new Invoice(client, req.date());

        // Build lines and compute totals
        BigDecimal totalHt = BigDecimal.ZERO;
        BigDecimal totalTva = BigDecimal.ZERO;

        for (InvoiceLineRequest lineReq : req.lines()) {
            validateVat(lineReq.vatRate());
            InvoiceLine line = new InvoiceLine();
            line.setDescription(lineReq.description());
            line.setQuantity(lineReq.quantity());
            line.setUnitPriceHt(lineReq.unitPriceHt());
            line.setVatRate(lineReq.vatRate());
            invoice.addLine(line);

            BigDecimal lineHt = lineReq.unitPriceHt().multiply(BigDecimal.valueOf(lineReq.quantity()));
            BigDecimal rate = BigDecimal.valueOf(lineReq.vatRate().getRate()).divide(BigDecimal.valueOf(100), 4, RoundingMode.HALF_UP);
            BigDecimal lineTva = lineHt.multiply(rate);
            totalHt = totalHt.add(lineHt);
            totalTva = totalTva.add(lineTva);
        }

        BigDecimal totalTtc = totalHt.add(totalTva);
        totalHt = scale2(totalHt);
        totalTva = scale2(totalTva);
        totalTtc = scale2(totalTtc);

        invoice.setTotalHt(totalHt);
        invoice.setTotalTva(totalTva);
        invoice.setTotalTtc(totalTtc);

        Invoice saved = invoiceRepository.save(invoice);
        return toDTO(saved);
    }

    private void validateVat(VatRate rate) {
        if (rate == null) throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "VAT rate is required");
        // Enum already restricts allowed values
    }

    public InvoiceDTO get(Long id) {
        Invoice inv = invoiceRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Invoice not found"));
        return toDTO(inv);
    }

    public List<InvoiceDTO> search(Long clientId, LocalDate start, LocalDate end) {
        List<Invoice> res = new ArrayList<>();
        if (clientId != null && start != null && end != null) {
            res = invoiceRepository.findByClientIdAndDateBetween(clientId, start, end);
        } else if (clientId != null) {
            res = invoiceRepository.findByClientId(clientId);
        } else if (start != null && end != null) {
            res = invoiceRepository.findByDateBetween(start, end);
        } else {
            res = invoiceRepository.findAll();
        }
        return res.stream().map(this::toDTO).toList();
    }

    private InvoiceDTO toDTO(Invoice inv) {
        List<InvoiceLineDTO> lineDTOs = inv.getLines().stream().map(line -> {
            BigDecimal lineHt = line.getUnitPriceHt().multiply(BigDecimal.valueOf(line.getQuantity()));
            BigDecimal rate = BigDecimal.valueOf(line.getVatRate().getRate()).divide(BigDecimal.valueOf(100), 4, RoundingMode.HALF_UP);
            BigDecimal lineTva = lineHt.multiply(rate);
            BigDecimal lineTtc = lineHt.add(lineTva);
            return new InvoiceLineDTO(
                    line.getId(),
                    line.getDescription(),
                    line.getQuantity(),
                    scale2(line.getUnitPriceHt()),
                    line.getVatRate(),
                    scale2(lineHt),
                    scale2(lineTva),
                    scale2(lineTtc)
            );
        }).toList();

        return new InvoiceDTO(
                inv.getId(),
                inv.getClient().getId(),
                inv.getDate(),
                lineDTOs,
                scale2(inv.getTotalHt()),
                scale2(inv.getTotalTva()),
                scale2(inv.getTotalTtc())
        );
    }

    private BigDecimal scale2(BigDecimal v) {
        return v.setScale(2, RoundingMode.HALF_UP);
    }
}
