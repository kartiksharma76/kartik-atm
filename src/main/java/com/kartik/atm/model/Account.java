package com.kartik.atm.model;
import jakarta.persistence.*;
import lombok.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Entity @Table(name="accounts")
@Data @NoArgsConstructor @AllArgsConstructor @Builder
public class Account {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY)
    private Long id;

    @Column(unique=true,nullable=false,length=20)
    private String accountNumber;

    @Enumerated(EnumType.STRING) private AccountType accountType;

    @Column(precision=15,scale=2)
    @Builder.Default private BigDecimal balance = BigDecimal.ZERO;

    @Column(precision=15,scale=2)
    @Builder.Default private BigDecimal overdraftLimit = BigDecimal.ZERO;

    @Column(precision=15,scale=2)
    @Builder.Default private BigDecimal dailyWithdrawLimit = new BigDecimal("50000");

    @Column(precision=15,scale=2)
    @Builder.Default private BigDecimal withdrawnToday = BigDecimal.ZERO;

    @Column(precision=15,scale=2)
    @Builder.Default private BigDecimal minimumBalance = new BigDecimal("500");

    @Column(precision=5,scale=2)
    @Builder.Default private BigDecimal interestRate = new BigDecimal("4.00");

    @Enumerated(EnumType.STRING)
    @Builder.Default private AccountStatus status = AccountStatus.ACTIVE;

    @ManyToOne(fetch=FetchType.LAZY)
    @JoinColumn(name="user_id") private User user;

    @Column(length=15) @Builder.Default private String ifscCode = "KATM0001234";
    @Column(length=100) private String branchName;
    @Column(length=10) private String micrCode;
    private LocalDateTime openedAt;
    private LocalDateTime lastTransactionAt;
    private LocalDateTime withdrawResetAt;

    // ATM Card
    @Builder.Default private boolean atmCardIssued = false;
    @Column(length=20) private String atmCardNumber;
    @Column(length=255) private String atmPin; // BCrypt hashed
    @Builder.Default private int failedPinAttempts = 0;
    @Builder.Default private boolean cardBlocked = false;
    private LocalDateTime cardExpiryDate;

    // Nominee
    private String nomineeName;
    private String nomineeRelation;

    @OneToMany(mappedBy="account", cascade=CascadeType.ALL, fetch=FetchType.LAZY)
    private List<Transaction> transactions;

    @PrePersist public void prePersist() { openedAt = LocalDateTime.now(); }

    public enum AccountType { SAVINGS, CURRENT, FIXED_DEPOSIT, RECURRING_DEPOSIT }
    public enum AccountStatus { ACTIVE, INACTIVE, FROZEN, CLOSED }
}
