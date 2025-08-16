package com.example.billing.service;

import com.example.billing.dto.InvoiceLineRequest;
import com.example.billing.model.VatRate;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class InvoiceServiceMathTest {

    @Test
    void testVatComputation() {
        BigDecimal unit = new BigDecimal("100.00");
        int qty = 3;
        BigDecimal lineHt = unit.multiply(BigDecimal.valueOf(qty)); // 300.00
        BigDecimal rate = BigDecimal.valueOf(VatRate.VAT_20.getRate()).divide(BigDecimal.valueOf(100), 4, RoundingMode.HALF_UP);
        BigDecimal lineTva = lineHt.multiply(rate); // 60.00
        BigDecimal ttc = lineHt.add(lineTva); // 360.00

        assertEquals(new BigDecimal("300.00"), lineHt.setScale(2, RoundingMode.HALF_UP));
        assertEquals(new BigDecimal("60.00"), lineTva.setScale(2, RoundingMode.HALF_UP));
        assertEquals(new BigDecimal("360.00"), ttc.setScale(2, RoundingMode.HALF_UP));
    }
}
