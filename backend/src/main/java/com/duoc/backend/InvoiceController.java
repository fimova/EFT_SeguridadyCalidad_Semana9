package com.duoc.backend;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/invoices")
public class InvoiceController {

    private static final BigDecimal DEFAULT_VAT_RATE = new BigDecimal("0.19");

    @Autowired
    private InvoiceRepository invoiceRepository;

    @Autowired
    private AppointmentRepository appointmentRepository;

    @PostMapping("/appointments/{appointmentId}")
    public ResponseEntity<?> createInvoiceForAppointment(
            @PathVariable Integer appointmentId,
            @RequestBody InvoiceDTO dto) {

        try {
            if (!appointmentRepository.existsById(appointmentId)) {
                return ResponseEntity.badRequest()
                        .body("Appointment not found for appointmentId: " + appointmentId);
            }

            List<Invoice> existingInvoices = invoiceRepository.findByAppointmentId(appointmentId);
            if (!existingInvoices.isEmpty()) {
                return ResponseEntity.status(HttpStatus.CONFLICT)
                        .body("An invoice already exists for appointmentId: " + appointmentId);
            }

            String validationError = validateInvoicePayload(dto);
            if (validationError != null) {
                return ResponseEntity.badRequest().body(validationError);
            }

            Invoice invoice = InvoiceMapper.toEntity(dto);

            invoice.setAppointmentId(appointmentId);

            if (invoice.getIssueDate() == null) {
                invoice.setIssueDate(LocalDate.now());
            }

            if (invoice.getVatRate() == null) {
                invoice.setVatRate(DEFAULT_VAT_RATE);
            }

            for (InvoiceLineItem item : invoice.getItems()) {
                item.setInvoice(invoice);
                item.recalculateLineTotal();
            }

            invoice.calculateTotals();

            Invoice saved = invoiceRepository.save(invoice);

            return ResponseEntity.status(HttpStatus.CREATED)
                    .body(InvoiceMapper.toDTO(saved));

        } catch (Exception e) {
            Map<String, String> error = new HashMap<>();
            error.put("message", "Error al generar factura: " + e.getMessage());
            return ResponseEntity.badRequest().body(error);
        }
    }

    @GetMapping
    public ResponseEntity<List<InvoiceDTO>> getAllInvoices() {
        try {
            List<Invoice> invoices = (List<Invoice>) invoiceRepository.findAll();

            List<InvoiceDTO> dtos = invoices.stream()
                    .map(InvoiceMapper::toDTO)
                    .toList();

            return ResponseEntity.ok(dtos);

        } catch (Exception e) {
            return ResponseEntity.internalServerError().build();
        }
    }

    @GetMapping("/{id}")
    public ResponseEntity<InvoiceDTO> getInvoiceById(@PathVariable Integer id) {
        try {
            Optional<Invoice> invoice = invoiceRepository.findById(id);

            return invoice
                    .map(i -> ResponseEntity.ok(InvoiceMapper.toDTO(i)))
                    .orElseGet(() -> ResponseEntity.notFound().build());

        } catch (Exception e) {
            return ResponseEntity.internalServerError().build();
        }
    }

    @GetMapping("/appointment/{appointmentId}")
    public ResponseEntity<?> getInvoiceByAppointment(@PathVariable Integer appointmentId) {
        try {
            if (!appointmentRepository.existsById(appointmentId)) {
                return ResponseEntity.notFound().build();
            }

            List<Invoice> invoices = invoiceRepository.findByAppointmentId(appointmentId);

            if (invoices.isEmpty()) {
                return ResponseEntity.notFound().build();
            }

            return ResponseEntity.ok(
                    InvoiceMapper.toDTO(invoices.get(0))
            );

        } catch (Exception e) {
            return ResponseEntity.internalServerError().build();
        }
    }

    private String validateInvoicePayload(InvoiceDTO dto) {
        if (dto == null) {
            return "Invoice payload is required";
        }

        if (dto.getItems() == null || dto.getItems().isEmpty()) {
            return "Invoice must include at least one detail item";
        }

        if (dto.getVatRate() != null && dto.getVatRate().compareTo(BigDecimal.ZERO) < 0) {
            return "vatRate cannot be negative";
        }

        for (int i = 0; i < dto.getItems().size(); i++) {
            InvoiceLineItemDTO item = dto.getItems().get(i);
            int lineNumber = i + 1;

            if (item.getType() == null) {
                return "Item " + lineNumber + " must define type";
            }

            if (item.getDescription() == null || item.getDescription().trim().isEmpty()) {
                return "Item " + lineNumber + " must include a description";
            }

            if (item.getQuantity() == null || item.getQuantity() <= 0) {
                return "Item " + lineNumber + " must include a quantity greater than zero";
            }

            if (item.getUnitPrice() == null || item.getUnitPrice().compareTo(BigDecimal.ZERO) < 0) {
                return "Item " + lineNumber + " must include a unitPrice >= 0";
            }
        }

        return null;
    }
}
