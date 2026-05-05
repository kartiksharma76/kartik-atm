package com.kartik.atm.service;
import com.kartik.atm.model.Loan;
import com.kartik.atm.util.AccountNumberGenerator;
import com.kartik.atm.model.User;
import com.kartik.atm.repository.LoanRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service @Transactional
public class LoanService {
    @Autowired private LoanRepository repo;

    public Loan applyLoan(User user, Loan.LoanType type, BigDecimal amount, int tenureMonths, String purpose) {
        if (amount.compareTo(new BigDecimal("10000")) < 0) throw new RuntimeException("Minimum loan amount is ₹10,000");
        double rate = getInterestRate(type);
        BigDecimal emi = calculateEmi(amount, rate, tenureMonths);
        String loanNum;
        do { loanNum = AccountNumberGenerator.generateLoanNumber(); }
        while (repo.existsByLoanNumber(loanNum));
        return repo.save(Loan.builder()
            .loanNumber(loanNum).user(user).loanType(type)
            .principalAmount(amount).outstandingAmount(amount)
            .interestRate(rate).tenureMonths(tenureMonths).emiAmount(emi)
            .status(Loan.LoanStatus.PENDING).totalPaid(BigDecimal.ZERO)
            .purpose(purpose).build());
    }

    private double getInterestRate(Loan.LoanType type) {
        return switch (type) {
            case HOME -> 8.5; case PERSONAL -> 14.0; case VEHICLE -> 10.5;
            case EDUCATION -> 9.0; case BUSINESS -> 12.0; case GOLD -> 7.5;
        };
    }

    public BigDecimal calculateEmi(BigDecimal principal, double annualRate, int months) {
        double r = annualRate / (12.0 * 100.0);
        double emi = principal.doubleValue() * r * Math.pow(1 + r, months) / (Math.pow(1 + r, months) - 1);
        return BigDecimal.valueOf(emi).setScale(2, RoundingMode.HALF_UP);
    }

    public Loan approveLoan(Long id, String approvedBy) {
        Loan loan = repo.findById(id).orElseThrow();
        loan.setStatus(Loan.LoanStatus.ACTIVE);
        loan.setApprovedBy(approvedBy);
        loan.setApprovedAt(LocalDateTime.now());
        loan.setStartDate(LocalDate.now());
        loan.setEndDate(LocalDate.now().plusMonths(loan.getTenureMonths()));
        loan.setNextEmiDate(LocalDate.now().plusMonths(1));
        return repo.save(loan);
    }

    public Loan rejectLoan(Long id) {
        Loan loan = repo.findById(id).orElseThrow();
        loan.setStatus(Loan.LoanStatus.REJECTED);
        return repo.save(loan);
    }

    public List<Loan> getUserLoans(Long userId) { return repo.findByUserId(userId); }
    public List<Loan> getAllLoans()              { return repo.findAllByOrderByAppliedAtDesc(); }
    public List<Loan> getPendingLoans()          { return repo.findByStatus(Loan.LoanStatus.PENDING); }
    public Optional<Loan> findById(Long id)      { return repo.findById(id); }
    public long countAll()                       { return repo.count(); }
    public long countPending()                   { return repo.countByStatus(Loan.LoanStatus.PENDING); }
}
