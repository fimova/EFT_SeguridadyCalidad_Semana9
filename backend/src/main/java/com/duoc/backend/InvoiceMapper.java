package com.duoc.backend;

import java.util.List;

public class InvoiceMapper {

    public static InvoiceDTO toDTO(Invoice invoice) {
        if (invoice == null) return null;

        List<InvoiceLineItemDTO> items = invoice.getItems() == null ? List.of() :
                invoice.getItems().stream()
                        .map(item -> new InvoiceLineItemDTO(
                                item.getId(),
                                item.getType().name(),
                                item.getDescription(),
                                item.getQuantity(),
                                item.getUnitPrice()
                        ))
                        .toList();

        return new InvoiceDTO(
                invoice.getId(),
                invoice.getAppointmentId(),
                invoice.getIssueDate(),
                invoice.getVatRate(),
                invoice.getSubtotal(),
                invoice.getVatAmount(),
                invoice.getTotal(),
                invoice.getNotes(),
                items
        );
    }

    public static Invoice toEntity(InvoiceDTO dto) {
        if (dto == null) return null;

        Invoice invoice = new Invoice();
        invoice.setId(dto.getId());
        invoice.setAppointmentId(dto.getAppointmentId());
        invoice.setIssueDate(dto.getIssueDate());
        invoice.setVatRate(dto.getVatRate());
        invoice.setNotes(dto.getNotes());

        if (dto.getItems() != null) {
            List<InvoiceLineItem> items = dto.getItems().stream()
                    .map(i -> {
                        InvoiceLineItem item = new InvoiceLineItem();
                        item.setId(i.getId());
                        item.setType(InvoiceLineItemType.valueOf(i.getType()));
                        item.setDescription(i.getDescription());
                        item.setQuantity(i.getQuantity());
                        item.setUnitPrice(i.getUnitPrice());
                        item.setInvoice(invoice); // 🔥 importante
                        return item;
                    })
                    .toList();

            invoice.setItems(items);
        }

        return invoice;
    }
}
