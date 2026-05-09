package com.duoc.backend;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class InvoiceControllerTest {

    @Mock
    private InvoiceRepository invoiceRepository;

    @Mock
    private AppointmentRepository appointmentRepository;

    @InjectMocks
    private InvoiceController invoiceController;

    private InvoiceDTO validInvoice;
    private InvoiceLineItemDTO validItem;

    @BeforeEach
    void setUp() {
        validItem = new InvoiceLineItemDTO(
                null,
                "SERVICE",
                "Consulta veterinaria",
                1,
                new BigDecimal("25000")
        );

        validInvoice = new InvoiceDTO();
        validInvoice.setItems(List.of(validItem));
    }

    // ── CREATE ───────────────────────────────────────────────────────────────

    @Test
    void createInvoiceShouldReturnCreatedWhenValid() {
        when(appointmentRepository.existsById(10)).thenReturn(true);
        when(invoiceRepository.findByAppointmentId(10)).thenReturn(List.of());

        Invoice saved = new Invoice();
        saved.setId(1);

        when(invoiceRepository.save(any())).thenReturn(saved);

        ResponseEntity<?> response =
                invoiceController.createInvoiceForAppointment(10, validInvoice);

        assertEquals(HttpStatus.CREATED, response.getStatusCode());
        assertTrue(response.getBody() instanceof InvoiceDTO);

        InvoiceDTO body = (InvoiceDTO) response.getBody();
        assertEquals(1, body.getId());
    }

    @Test
    void createInvoiceShouldSetIssueDateAndVatRateWhenNull() {
        validInvoice.setIssueDate(null);
        validInvoice.setVatRate(null);

        when(appointmentRepository.existsById(10)).thenReturn(true);
        when(invoiceRepository.findByAppointmentId(10)).thenReturn(List.of());
        when(invoiceRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        invoiceController.createInvoiceForAppointment(10, validInvoice);

        ArgumentCaptor<Invoice> captor = ArgumentCaptor.forClass(Invoice.class);
        verify(invoiceRepository).save(captor.capture());

        Invoice saved = captor.getValue();

        assertNotNull(saved.getIssueDate());
        assertEquals(new BigDecimal("0.19"), saved.getVatRate());
    }

    @Test
    void createInvoiceShouldReturnBadRequestWhenAppointmentNotFound() {
        when(appointmentRepository.existsById(99)).thenReturn(false);

        ResponseEntity<?> response =
                invoiceController.createInvoiceForAppointment(99, validInvoice);

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertEquals("Appointment not found for appointmentId: 99", response.getBody());

        verify(invoiceRepository, never()).save(any());
    }

    @Test
    void createInvoiceShouldReturnConflictWhenInvoiceAlreadyExists() {
        when(appointmentRepository.existsById(10)).thenReturn(true);
        when(invoiceRepository.findByAppointmentId(10)).thenReturn(List.of(new Invoice()));

        ResponseEntity<?> response =
                invoiceController.createInvoiceForAppointment(10, validInvoice);

        assertEquals(HttpStatus.CONFLICT, response.getStatusCode());
        assertEquals("An invoice already exists for appointmentId: 10", response.getBody());

        verify(invoiceRepository, never()).save(any());
    }

    @Test
    void createInvoiceShouldReturnBadRequestWhenItemsIsEmpty() {
        InvoiceDTO dto = new InvoiceDTO();
        dto.setItems(List.of());

        when(appointmentRepository.existsById(10)).thenReturn(true);
        when(invoiceRepository.findByAppointmentId(10)).thenReturn(List.of());

        ResponseEntity<?> response =
                invoiceController.createInvoiceForAppointment(10, dto);

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertEquals("Invoice must include at least one detail item", response.getBody());
    }

    @Test
    void createInvoiceShouldReturnBadRequestWhenItemTypeMissing() {
        InvoiceLineItemDTO item = new InvoiceLineItemDTO(
                null, null, "Consulta", 1, new BigDecimal("10000")
        );

        InvoiceDTO dto = new InvoiceDTO();
        dto.setItems(List.of(item));

        when(appointmentRepository.existsById(10)).thenReturn(true);
        when(invoiceRepository.findByAppointmentId(10)).thenReturn(List.of());

        ResponseEntity<?> response =
                invoiceController.createInvoiceForAppointment(10, dto);

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertEquals("Item 1 must define type", response.getBody());
    }

    @Test
    void createInvoiceShouldReturnBadRequestWhenItemDescriptionBlank() {
        InvoiceLineItemDTO item = new InvoiceLineItemDTO(
                null, "SERVICE", "  ", 1, new BigDecimal("10000")
        );

        InvoiceDTO dto = new InvoiceDTO();
        dto.setItems(List.of(item));

        when(appointmentRepository.existsById(10)).thenReturn(true);
        when(invoiceRepository.findByAppointmentId(10)).thenReturn(List.of());

        ResponseEntity<?> response =
                invoiceController.createInvoiceForAppointment(10, dto);

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertEquals("Item 1 must include a description", response.getBody());
    }

    @Test
    void createInvoiceShouldReturnBadRequestWhenItemQuantityZero() {
        InvoiceLineItemDTO item = new InvoiceLineItemDTO(
                null, "SERVICE", "Consulta", 0, new BigDecimal("10000")
        );

        InvoiceDTO dto = new InvoiceDTO();
        dto.setItems(List.of(item));

        when(appointmentRepository.existsById(10)).thenReturn(true);
        when(invoiceRepository.findByAppointmentId(10)).thenReturn(List.of());

        ResponseEntity<?> response =
                invoiceController.createInvoiceForAppointment(10, dto);

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertEquals("Item 1 must include a quantity greater than zero", response.getBody());
    }

    @Test
    void createInvoiceShouldReturnBadRequestWhenItemUnitPriceNegative() {
        InvoiceLineItemDTO item = new InvoiceLineItemDTO(
                null, "SERVICE", "Consulta", 1, new BigDecimal("-1")
        );

        InvoiceDTO dto = new InvoiceDTO();
        dto.setItems(List.of(item));

        when(appointmentRepository.existsById(10)).thenReturn(true);
        when(invoiceRepository.findByAppointmentId(10)).thenReturn(List.of());

        ResponseEntity<?> response =
                invoiceController.createInvoiceForAppointment(10, dto);

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertEquals("Item 1 must include a unitPrice >= 0", response.getBody());
    }

    @Test
    void createInvoiceShouldReturnBadRequestWhenVatRateNegative() {
        validInvoice.setVatRate(new BigDecimal("-0.05"));

        when(appointmentRepository.existsById(10)).thenReturn(true);
        when(invoiceRepository.findByAppointmentId(10)).thenReturn(List.of());

        ResponseEntity<?> response =
                invoiceController.createInvoiceForAppointment(10, validInvoice);

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertEquals("vatRate cannot be negative", response.getBody());
    }

    @Test
    void createInvoiceShouldReturnBadRequestWhenRepositoryThrows() {
        when(appointmentRepository.existsById(10)).thenReturn(true);
        when(invoiceRepository.findByAppointmentId(10)).thenReturn(List.of());
        when(invoiceRepository.save(any())).thenThrow(new RuntimeException("DB down"));

        ResponseEntity<?> response =
                invoiceController.createInvoiceForAppointment(10, validInvoice);

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertInstanceOf(Map.class, response.getBody());
    }

    // ── GET ALL ───────────────────────────────────────────────────────────────

    @Test
    void getAllInvoicesShouldReturnOk() {
        when(invoiceRepository.findAll()).thenReturn(List.of(new Invoice()));

        ResponseEntity<List<InvoiceDTO>> response =
                invoiceController.getAllInvoices();

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(1, response.getBody().size());
    }

    @Test
    void getAllInvoicesShouldReturnInternalServerError() {
        when(invoiceRepository.findAll()).thenThrow(new RuntimeException());

        ResponseEntity<List<InvoiceDTO>> response =
                invoiceController.getAllInvoices();

        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode());
    }

    // ── GET BY ID ─────────────────────────────────────────────────────────────

    @Test
    void getInvoiceByIdShouldReturnOk() {
        Invoice inv = new Invoice();
        inv.setId(1);

        when(invoiceRepository.findById(1)).thenReturn(Optional.of(inv));

        ResponseEntity<InvoiceDTO> response =
                invoiceController.getInvoiceById(1);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(1, response.getBody().getId());
    }

    @Test
    void getInvoiceByIdShouldReturnNotFound() {
        when(invoiceRepository.findById(99)).thenReturn(Optional.empty());

        ResponseEntity<InvoiceDTO> response =
                invoiceController.getInvoiceById(99);

        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
    }

    // ── GET BY APPOINTMENT ────────────────────────────────────────────────────

    @Test
    void getInvoiceByAppointmentShouldReturnOk() {
        Invoice inv = new Invoice();
        inv.setId(1);

        when(appointmentRepository.existsById(10)).thenReturn(true);
        when(invoiceRepository.findByAppointmentId(10)).thenReturn(List.of(inv));

        ResponseEntity<?> response =
                invoiceController.getInvoiceByAppointment(10);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertTrue(response.getBody() instanceof InvoiceDTO);
    }

    @Test
    void getInvoiceByAppointmentShouldReturnNotFound() {
        when(appointmentRepository.existsById(99)).thenReturn(false);

        ResponseEntity<?> response =
                invoiceController.getInvoiceByAppointment(99);

        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
    }
}
