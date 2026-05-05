package com.kartik.atm.repository;
import com.kartik.atm.model.Loan;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface LoanRepository extends JpaRepository<Loan, Long> {
    List<Loan> findByUserId(Long userId);
    List<Loan> findByStatus(Loan.LoanStatus status);
    List<Loan> findAllByOrderByAppliedAtDesc();
    boolean existsByLoanNumber(String loanNumber);
    long countByStatus(Loan.LoanStatus status);
}
