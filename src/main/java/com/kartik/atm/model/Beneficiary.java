package com.kartik.atm.model;
import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;

@Entity @Table(name="beneficiaries") @Data @NoArgsConstructor @AllArgsConstructor @Builder
public class Beneficiary {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
    @ManyToOne(fetch=FetchType.LAZY) @JoinColumn(name="user_id") private User user;
    private String name;
    private String accountNumber;
    private String bankName;
    private String ifscCode;
    private String nickname;
    @Enumerated(EnumType.STRING) private BeneficiaryStatus status = BeneficiaryStatus.ACTIVE;
    private LocalDateTime addedAt;
    @PrePersist public void prePersist(){ addedAt = LocalDateTime.now(); }
    public enum BeneficiaryStatus { ACTIVE, DELETED }
}
