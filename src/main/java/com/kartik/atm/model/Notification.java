package com.kartik.atm.model;
import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;

@Entity @Table(name="notifications") @Data @NoArgsConstructor @AllArgsConstructor @Builder
public class Notification {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
    @ManyToOne(fetch=FetchType.LAZY) @JoinColumn(name="user_id") private User user;
    private String title;
    private String message;
    @Enumerated(EnumType.STRING) private NotificationType type = NotificationType.INFO;
    private boolean isRead = false;
    private LocalDateTime createdAt;
    @PrePersist public void prePersist(){ createdAt = LocalDateTime.now(); }
    public enum NotificationType { INFO, SUCCESS, WARNING, DANGER }
}
