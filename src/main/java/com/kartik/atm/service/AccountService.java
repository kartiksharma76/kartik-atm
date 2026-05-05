package com.kartik.atm.service;
import com.kartik.atm.model.Account;
import com.kartik.atm.util.AccountNumberGenerator;
import com.kartik.atm.model.User;
import com.kartik.atm.repository.AccountRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.Random;

@Service @Transactional
public class AccountService {
    @Autowired private AccountRepository accountRepo;
    @Autowired private PasswordEncoder passwordEncoder;

    public Account createAccount(User user, Account.AccountType type) {
        BigDecimal intRate = switch(type) {
            case SAVINGS -> new BigDecimal("4.00");
            case CURRENT -> BigDecimal.ZERO;
            case FIXED_DEPOSIT -> new BigDecimal("7.50");
            case RECURRING_DEPOSIT -> new BigDecimal("6.50");
        };
        Account account = Account.builder()
            .accountNumber(generateAccountNumber())
            .accountType(type).balance(BigDecimal.ZERO)
            .status(Account.AccountStatus.ACTIVE).user(user)
            .branchName("Main Branch, Delhi").ifscCode("KATM0001234")
            .micrCode("110KATM01").interestRate(intRate)
            .dailyWithdrawLimit(new BigDecimal("50000"))
            .withdrawnToday(BigDecimal.ZERO).build();
        return accountRepo.save(account);
    }

    private String generateAccountNumber() {
        String num;
        do { num = AccountNumberGenerator.generate(); }
        while (accountRepo.existsByAccountNumber(num));
        return num;
    }

    public Optional<Account> findByAccountNumber(String num) { return accountRepo.findByAccountNumber(num); }
    public List<Account> findByUser(User user) { return accountRepo.findByUser(user); }
    public List<Account> findByUserId(Long id) { return accountRepo.findByUserId(id); }
    public List<Account> findAll() { return accountRepo.findAll(); }
    public long countAll() { return accountRepo.count(); }
    public Optional<Account> findById(Long id) { return accountRepo.findById(id); }
    public Account save(Account account) { return accountRepo.save(account); }

    public BigDecimal getTotalDeposits() {
        BigDecimal v = accountRepo.getTotalDeposits();
        return v != null ? v : BigDecimal.ZERO;
    }

    // ATM card management
    public String issueAtmCard(Long accountId) {
        Account account = accountRepo.findById(accountId).orElseThrow();
        if (account.isAtmCardIssued()) throw new RuntimeException("ATM card already issued");
        String cardNum = AccountNumberGenerator.generateCardNumber();
        account.setAtmCardIssued(true);
        account.setAtmCardNumber(cardNum);
        account.setCardExpiryDate(LocalDateTime.now().plusYears(5));
        accountRepo.save(account);
        return cardNum;
    }

    public boolean setAtmPin(Long accountId, String pin) {
        if (!pin.matches("\\d{4}")) throw new RuntimeException("PIN must be 4 digits");
        Account account = accountRepo.findById(accountId).orElseThrow();
        account.setAtmPin(passwordEncoder.encode(pin));
        account.setFailedPinAttempts(0);
        account.setCardBlocked(false);
        accountRepo.save(account);
        return true;
    }

    public boolean verifyAtmPin(Long accountId, String pin) {
        Account account = accountRepo.findById(accountId).orElseThrow();
        if (account.isCardBlocked()) throw new RuntimeException("ATM card is blocked. Contact support.");
        if (account.getAtmPin() == null) throw new RuntimeException("ATM PIN not set");
        boolean match = passwordEncoder.matches(pin, account.getAtmPin());
        if (!match) {
            account.setFailedPinAttempts(account.getFailedPinAttempts() + 1);
            if (account.getFailedPinAttempts() >= 3) account.setCardBlocked(true);
            accountRepo.save(account);
            throw new RuntimeException(account.isCardBlocked()
                ? "Card blocked after 3 wrong attempts" : "Invalid PIN");
        }
        account.setFailedPinAttempts(0);
        accountRepo.save(account);
        return true;
    }

    public void updateNominee(Long accountId, String name, String relation) {
        Account a = accountRepo.findById(accountId).orElseThrow();
        a.setNomineeName(name); a.setNomineeRelation(relation);
        accountRepo.save(a);
    }

    public void resetDailyLimit(Long accountId) {
        Account a = accountRepo.findById(accountId).orElseThrow();
        a.setWithdrawnToday(BigDecimal.ZERO);
        a.setWithdrawResetAt(LocalDateTime.now());
        accountRepo.save(a);
    }

    // Formatting delegated to AccountNumberGenerator utility

    public void resetDailyLimits() {
        List<Account> all = accountRepo.findAll();
        all.forEach(a -> { a.setWithdrawnToday(java.math.BigDecimal.ZERO); accountRepo.save(a); });
        System.out.println("[KartikATM] Reset " + all.size() + " daily limits.");
    }
}
// This closing brace is already there, so we need to add before it
