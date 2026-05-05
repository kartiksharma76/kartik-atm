package com.kartik.atm.dto;

import com.kartik.atm.model.SupportTicket;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class SupportTicketRequest {

    @NotBlank(message = "Subject is required")
    @Size(max = 255, message = "Subject must be under 255 characters")
    private String subject;

    @NotBlank(message = "Description is required")
    @Size(max = 2000, message = "Description must be under 2000 characters")
    private String description;

    @NotNull(message = "Category is required")
    private SupportTicket.TicketCategory category;

    private SupportTicket.TicketPriority priority = SupportTicket.TicketPriority.MEDIUM;
}
