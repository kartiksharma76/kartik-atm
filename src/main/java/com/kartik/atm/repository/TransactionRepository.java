package com.kartik.atm.repository;
import com.kartik.atm.model.Transaction;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface TransactionRepository extends JpaRepository<Transaction, Long> {
    Optional<Transaction> findByTransactionId(String transactionId);
    List<Transaction> findByAccountIdOrderByCreatedAtDesc(Long accountId);
    List<Transaction> findByAccountIdOrderByCreatedAtDesc(Long accountId, Pageable pageable);
    List<Transaction> findByAccountIdAndCreatedAtBetweenOrderByCreatedAtDesc(Long accountId, LocalDateTime from, LocalDateTime to);
    List<Transaction> findByAccountIdAndTypeOrderByCreatedAtDesc(Long accountId, Transaction.TransactionType type);
    List<Transaction> findTop20ByOrderByCreatedAtDesc();
    List<Transaction> findAll(Sort sort);

    @Query("SELECT SUM(t.amount) FROM Transaction t WHERE t.type='DEPOSIT' AND t.status='SUCCESS'")
    BigDecimal getTotalDeposited();

    @Query("SELECT SUM(t.amount) FROM Transaction t WHERE t.type='WITHDRAWAL' AND t.status='SUCCESS'")
    BigDecimal getTotalWithdrawn();

    @Query("SELECT SUM(t.amount) FROM Transaction t WHERE t.type='TRANSFER' AND t.status='SUCCESS'")
    BigDecimal getTotalTransferred();

    long countByCreatedAtAfter(LocalDateTime dateTime);

    @Query("SELECT t FROM Transaction t WHERE t.account.user.id = :userId ORDER BY t.createdAt DESC")
    List<Transaction> findAllByUserId(@Param("userId") Long userId);

    @Query("SELECT t FROM Transaction t WHERE (UPPER(t.transactionId) LIKE UPPER(CONCAT('%',:q,'%')) OR UPPER(t.description) LIKE UPPER(CONCAT('%',:q,'%'))) ORDER BY t.createdAt DESC")
    List<Transaction> searchTransactions(@Param("q") String query);

    @Query("SELECT COUNT(t) FROM Transaction t WHERE t.createdAt BETWEEN :start AND :end")
    long countByDateRange(@Param("start") LocalDateTime start, @Param("end") LocalDateTime end);
}
