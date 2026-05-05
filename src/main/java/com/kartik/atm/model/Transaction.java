package com.kartik.atm.model;
import jakarta.persistence.*;
import lombok.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity @Table(name="transactions")
@Data @NoArgsConstructor @AllArgsConstructor @Builder
public class Transaction {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY)
    private Long id;

    @Column(unique=true,nullable=false,length=25)
    private String transactionId;

    @ManyToOne(fetch=FetchType.LAZY)
    @JoinColumn(name="account_id") private Account account;

    @Enumerated(EnumType.STRING) private TransactionType type;

    @Column(precision=15,scale=2) private BigDecimal amount;
    @Column(precision=15,scale=2) private BigDecimal balanceAfter;
    @Column(precision=15,scale=2) @Builder.Default private BigDecimal charges = BigDecimal.ZERO;

    @Column(length=255) private String description;
    @Column(length=50) private String referenceNumber;
    @Column(length=20) private String targetAccountNumber;
    @Column(length=30) @Builder.Default private String channel = "NET_BANKING";

    @Enumerated(EnumType.STRING)
    @Builder.Default private TransactionStatus status = TransactionStatus.SUCCESS;

    private LocalDateTime createdAt;
    @Column(length=50) private String ipAddress;
    @Column(length=500) private String remarks;
    @Column(length=50) private String upiId;
    private boolean reversed = false;

    @PrePersist public void prePersist() { createdAt = LocalDateTime.now(); }

    public enum TransactionType { DEPOSIT, WITHDRAWAL, TRANSFER, PAYMENT, REFUND, INTEREST, CHARGE, REVERSAL }
    public enum TransactionStatus { SUCCESS, FAILED, PENDING, REVERSED }
}
