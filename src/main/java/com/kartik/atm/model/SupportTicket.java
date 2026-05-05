package com.kartik.atm.model;
import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;

@Entity @Table(name="support_tickets") @Data @NoArgsConstructor @AllArgsConstructor @Builder
public class SupportTicket {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
    private String ticketNumber;
    @ManyToOne(fetch=FetchType.LAZY) @JoinColumn(name="user_id") private User user;
    private String subject;
    @Column(length=2000) private String description;
    @Enumerated(EnumType.STRING) private TicketCategory category = TicketCategory.GENERAL;
    @Enumerated(EnumType.STRING) private TicketStatus status = TicketStatus.OPEN;
    @Enumerated(EnumType.STRING) private TicketPriority priority = TicketPriority.MEDIUM;
    @Column(length=2000) private String adminResponse;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    @PrePersist public void prePersist(){ createdAt = LocalDateTime.now(); updatedAt = LocalDateTime.now(); }
    @PreUpdate public void preUpdate(){ updatedAt = LocalDateTime.now(); }
    public enum TicketCategory { GENERAL, TRANSACTION, ACCOUNT, CARD, LOAN, TECHNICAL }
    public enum TicketStatus { OPEN, IN_PROGRESS, RESOLVED, CLOSED }
    public enum TicketPriority { LOW, MEDIUM, HIGH, URGENT }
}
