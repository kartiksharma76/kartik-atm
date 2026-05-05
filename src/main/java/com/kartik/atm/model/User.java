package com.kartik.atm.model;
import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.*;
import java.time.LocalDateTime;
import java.util.List;

@Entity @Table(name="users")
@Data @NoArgsConstructor @AllArgsConstructor @Builder
public class User {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY)
    private Long id;

    @Column(unique=true,nullable=false,length=50)
    @NotBlank private String username;

    @Column(nullable=false)
    @NotBlank private String password;

    @Column(unique=true,nullable=false,length=100)
    @Email @NotBlank private String email;

    @Column(nullable=false,length=100)
    @NotBlank private String fullName;

    @Column(length=15)
    private String phone;

    @Enumerated(EnumType.STRING)
    @Column(nullable=false)
    @Builder.Default private Role role = Role.USER;

    @Enumerated(EnumType.STRING)
    @Column(nullable=false)
    @Builder.Default private UserStatus status = UserStatus.ACTIVE;

    @Column(length=500) private String profilePicture;
    @Column(columnDefinition="TEXT") private String address;
    @Column(length=20) private String aadhaarNumber;
    @Column(length=15) private String panNumber;

    private LocalDateTime createdAt;
    private LocalDateTime lastLogin;

    @Builder.Default private boolean twoFactorEnabled = false;

    // Security question
    private String securityQuestion;
    private String securityAnswer;

    @OneToMany(mappedBy="user", cascade=CascadeType.ALL, fetch=FetchType.LAZY)
    private List<Account> accounts;

    @OneToMany(mappedBy="user", cascade=CascadeType.ALL, fetch=FetchType.LAZY)
    private List<Loan> loans;

    @OneToMany(mappedBy="user", cascade=CascadeType.ALL, fetch=FetchType.LAZY)
    private List<Notification> notifications;

    @PrePersist
    public void prePersist() { createdAt = LocalDateTime.now(); }

    public enum Role { USER, ADMIN, MANAGER }
    public enum UserStatus { ACTIVE, INACTIVE, BLOCKED, PENDING }
}
