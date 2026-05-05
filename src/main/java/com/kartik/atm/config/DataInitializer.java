package com.kartik.atm.config;

import com.kartik.atm.model.*;
import com.kartik.atm.repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

@Component
public class DataInitializer implements CommandLineRunner {
    @Autowired private UserRepository userRepo;
    @Autowired private AccountRepository accountRepo;
    @Autowired private TransactionRepository txRepo;
    @Autowired private LoanRepository loanRepo;
    @Autowired private BeneficiaryRepository beneficiaryRepo;
    @Autowired private NotificationRepository notifRepo;
    @Autowired private PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) {
        if (userRepo.count() > 0) return; // skip if already initialized

        // === Admin ===
        User admin = User.builder()
            .username("admin").password(passwordEncoder.encode("admin123"))
            .email("admin@kartikatm.com").fullName("Kartik Admin")
            .phone("9876543210").role(User.Role.ADMIN).status(User.UserStatus.ACTIVE)
            .address("1 Admin Plaza, Connaught Place, New Delhi - 110001")
            .panNumber("ABCPA1234A").aadhaarNumber("1234-5678-9012").build();
        userRepo.save(admin);

        // === Demo User 1 - Rahul Kumar ===
        User rahul = User.builder()
            .username("demo").password(passwordEncoder.encode("demo123"))
            .email("rahul.kumar@email.com").fullName("Rahul Kumar")
            .phone("9876543211").role(User.Role.USER).status(User.UserStatus.ACTIVE)
            .address("42, Sector 15, Noida, UP - 201301")
            .panNumber("BCRPK5678B").aadhaarNumber("2345-6789-0123").build();
        rahul = userRepo.save(rahul);
        createDemoData(rahul, "KATM001100001", new BigDecimal("185750.50"), Account.AccountType.SAVINGS);

        // === Demo User 2 - Priya Sharma ===
        User priya = User.builder()
            .username("priya").password(passwordEncoder.encode("priya123"))
            .email("priya.sharma@email.com").fullName("Priya Sharma")
            .phone("9876543212").role(User.Role.USER).status(User.UserStatus.ACTIVE)
            .address("17, MG Road, Pune, Maharashtra - 411001")
            .panNumber("CDQPS7890C").build();
        priya = userRepo.save(priya);
        createDemoData(priya, "KATM001100002", new BigDecimal("342000.00"), Account.AccountType.CURRENT);

        // === Demo User 3 - Amit Singh ===
        User amit = User.builder()
            .username("amit").password(passwordEncoder.encode("amit123"))
            .email("amit.singh@email.com").fullName("Amit Singh")
            .phone("9876543213").role(User.Role.USER).status(User.UserStatus.ACTIVE)
            .address("8, Anna Salai, Chennai, TN - 600002")
            .panNumber("EFRSI2345D").build();
        amit = userRepo.save(amit);
        createDemoData(amit, "KATM001100003", new BigDecimal("78500.75"), Account.AccountType.SAVINGS);

        System.out.println("✅ KartikATM - Database initialized!");
        System.out.println("   Admin: admin / admin123");
        System.out.println("   User1: demo  / demo123");
        System.out.println("   User2: priya / priya123");
        System.out.println("   User3: amit  / amit123");
    }

    private void createDemoData(User user, String accNum, BigDecimal balance, Account.AccountType type) {
        Account account = Account.builder()
            .accountNumber(accNum).accountType(type).balance(balance)
            .status(Account.AccountStatus.ACTIVE).user(user)
            .branchName("Main Branch, Delhi").ifscCode("KATM0001234")
            .dailyWithdrawLimit(new BigDecimal("50000"))
            .withdrawnToday(BigDecimal.ZERO).build();
        account = accountRepo.save(account);

        // === Transactions ===
        String[][] txData = {
            {"DEPOSIT", "Initial Account Deposit", "100000", "BRANCH"},
            {"DEPOSIT", "Salary Credit - " + java.time.LocalDate.now().getMonth(), "75000", "NEFT"},
            {"WITHDRAWAL", "ATM Cash Withdrawal", "10000", "ATM"},
            {"TRANSFER", "Online Payment - Amazon", "3500", "NET_BANKING"},
            {"DEPOSIT", "Interest Credit", "2150", "SYSTEM"},
            {"WITHDRAWAL", "Grocery - DMart", "4200", "UPI"},
            {"DEPOSIT", "Freelance Payment", "25000", "IMPS"},
            {"WITHDRAWAL", "Electricity Bill", "2300", "BILL_PAY"},
            {"TRANSFER", "Rent Payment", "15000", "NEFT"},
            {"DEPOSIT", "Bonus Credit", "10000", "NEFT"},
        };
        BigDecimal bal = BigDecimal.ZERO;
        for (String[] d : txData) {
            Transaction.TransactionType txType = Transaction.TransactionType.valueOf(d[0]);
            BigDecimal amt = new BigDecimal(d[2]);
            if (txType == Transaction.TransactionType.DEPOSIT) bal = bal.add(amt);
            else bal = bal.subtract(amt);
            Transaction tx = Transaction.builder()
                .transactionId("TXN" + UUID.randomUUID().toString().replace("-","").substring(0,12).toUpperCase())
                .account(account).type(txType).amount(amt)
                .balanceAfter(bal.compareTo(BigDecimal.ZERO) > 0 ? bal : BigDecimal.ZERO)
                .description(d[1]).channel(d[3])
                .status(Transaction.TransactionStatus.SUCCESS).build();
            txRepo.save(tx);
        }

        // Second savings account
        Account savings2 = Account.builder()
            .accountNumber(accNum + "S").accountType(Account.AccountType.FIXED_DEPOSIT)
            .balance(new BigDecimal("50000")).status(Account.AccountStatus.ACTIVE)
            .user(user).branchName("Main Branch, Delhi").ifscCode("KATM0001234")
            .dailyWithdrawLimit(new BigDecimal("10000")).withdrawnToday(BigDecimal.ZERO).build();
        accountRepo.save(savings2);

        // === Loan ===
        Loan loan = Loan.builder()
            .loanNumber("LOAN" + UUID.randomUUID().toString().substring(0,8).toUpperCase())
            .user(user).loanType(Loan.LoanType.PERSONAL)
            .principalAmount(new BigDecimal("200000")).outstandingAmount(new BigDecimal("150000"))
            .interestRate(14.0).tenureMonths(36).emiAmount(new BigDecimal("6836.44"))
            .status(Loan.LoanStatus.ACTIVE).totalPaid(new BigDecimal("50000"))
            .startDate(java.time.LocalDate.now().minusMonths(6))
            .endDate(java.time.LocalDate.now().plusMonths(30))
            .nextEmiDate(java.time.LocalDate.now().plusDays(5))
            .purpose("Home Renovation").build();
        loanRepo.save(loan);

        // === Beneficiary ===
        Beneficiary b = Beneficiary.builder()
            .user(user).name("Parent Account").accountNumber("KATM001100002")
            .bankName("KartikATM Bank").ifscCode("KATM0001234").nickname("Dad")
            .status(Beneficiary.BeneficiaryStatus.ACTIVE).build();
        beneficiaryRepo.save(b);

        // === Notifications ===
        notifRepo.save(Notification.builder().user(user)
            .title("Welcome to KartikATM!").message("Your account has been activated. Explore all features!")
            .type(Notification.NotificationType.SUCCESS).isRead(false).build());
        notifRepo.save(Notification.builder().user(user)
            .title("Salary Credited").message("₹75,000 has been credited to your account.")
            .type(Notification.NotificationType.INFO).isRead(false).build());
        notifRepo.save(Notification.builder().user(user)
            .title("EMI Due Reminder").message("Your EMI of ₹6,836 is due in 5 days.")
            .type(Notification.NotificationType.WARNING).isRead(false).build());
    }
}
