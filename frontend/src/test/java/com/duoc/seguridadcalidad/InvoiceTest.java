package com.duoc.seguridadcalidad;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import org.junit.jupiter.api.Test;

class InvoiceTest {

    @Test
    void shouldSetAndGetValues() {
        Invoice invoice = new Invoice();

        invoice.setId(1L);
        invoice.setNotes("test");

        assertEquals(1L, invoice.getId());
        assertEquals("test", invoice.getNotes());
    }

    @Test
    void constructor_shouldAssignValues() {
        Invoice invoice = new Invoice(
                1L, 2L, LocalDate.now(),
                BigDecimal.ONE, BigDecimal.TEN,
                BigDecimal.ONE, BigDecimal.TEN,
                "note", List.of()
        );

        assertEquals(1L, invoice.getId());
        assertEquals("note", invoice.getNotes());
    }
}
