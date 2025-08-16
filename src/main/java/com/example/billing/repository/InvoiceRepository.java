package com.example.billing.repository;

import com.example.billing.model.Invoice;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.List;

public interface InvoiceRepository extends JpaRepository<Invoice, Long> {
    List<Invoice> findByClientId(Long clientId);
    List<Invoice> findByDateBetween(LocalDate start, LocalDate end);
    List<Invoice> findByClientIdAndDateBetween(Long clientId, LocalDate start, LocalDate end);
}
