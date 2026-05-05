package com.kartik.atm.repository;
import com.kartik.atm.model.Account;
import com.kartik.atm.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

@Repository
public interface AccountRepository extends JpaRepository<Account, Long> {
    Optional<Account> findByAccountNumber(String accountNumber);
    List<Account> findByUser(User user);
    List<Account> findByUserId(Long userId);
    boolean existsByAccountNumber(String accountNumber);
    Optional<Account> findByAtmCardNumber(String cardNumber);

    @Query("SELECT SUM(a.balance) FROM Account a WHERE a.status='ACTIVE'")
    BigDecimal getTotalDeposits();

    @Query("SELECT COUNT(a) FROM Account a WHERE a.accountType=?1")
    long countByType(Account.AccountType type);

    List<Account> findByStatus(Account.AccountStatus status);

    @Query("SELECT COUNT(a) FROM Account a WHERE a.status='ACTIVE'")
    long countActiveAccounts();
}
