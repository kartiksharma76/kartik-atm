package com.kartik.atm.model;
import jakarta.persistence.*;
import lombok.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity @Table(name="loans") @Data @NoArgsConstructor @AllArgsConstructor @Builder
public class Loan {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
    private String loanNumber;
    @ManyToOne(fetch=FetchType.LAZY) @JoinColumn(name="user_id") private User user;
    @Enumerated(EnumType.STRING) private LoanType loanType;
    @Column(precision=15,scale=2) private BigDecimal principalAmount;
    @Column(precision=15,scale=2) private BigDecimal outstandingAmount;
    private Double interestRate;
    private Integer tenureMonths;
    @Column(precision=15,scale=2) private BigDecimal emiAmount;
    @Enumerated(EnumType.STRING) private LoanStatus status = LoanStatus.PENDING;
    private LocalDate startDate;
    private LocalDate endDate;
    private LocalDate nextEmiDate;
    @Column(precision=15,scale=2) private BigDecimal totalPaid = BigDecimal.ZERO;
    private LocalDateTime appliedAt;
    private LocalDateTime approvedAt;
    private String approvedBy;
    private String purpose;
    @PrePersist public void prePersist(){appliedAt=LocalDateTime.now();}
    public enum LoanType{HOME,PERSONAL,VEHICLE,EDUCATION,BUSINESS,GOLD}
    public enum LoanStatus{PENDING,APPROVED,ACTIVE,CLOSED,REJECTED,DEFAULTED}
}
