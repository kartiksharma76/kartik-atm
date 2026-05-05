package com.kartik.atm.service;
import com.kartik.atm.model.*;
import com.kartik.atm.util.AccountNumberGenerator;
import com.kartik.atm.repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;

@Service @Transactional
public class TransactionService {
    @Autowired private TransactionRepository txRepo;
    @Autowired private AccountRepository accountRepo;

    private Account getActiveAccount(Long id) {
        Account a = accountRepo.findById(id).orElseThrow(() -> new RuntimeException("Account not found"));
        if (a.getStatus() != Account.AccountStatus.ACTIVE)
            throw new RuntimeException("Account is " + a.getStatus().name().toLowerCase() + ". Cannot process transaction.");
        return a;
    }

    public Transaction deposit(Long accountId, BigDecimal amount, String desc, String channel) {
        if (amount.compareTo(BigDecimal.ONE) < 0) throw new RuntimeException("Minimum deposit is ₹1");
        if (amount.compareTo(new BigDecimal("1000000")) > 0) throw new RuntimeException("Maximum single deposit is ₹10,00,000");
        Account account = getActiveAccount(accountId);
        account.setBalance(account.getBalance().add(amount));
        account.setLastTransactionAt(LocalDateTime.now());
        accountRepo.save(account);
        return saveTx(account, Transaction.TransactionType.DEPOSIT, amount, account.getBalance(), desc, channel, null);
    }

    public Transaction withdraw(Long accountId, BigDecimal amount, String desc, String channel) {
        if (amount.compareTo(BigDecimal.ONE) < 0) throw new RuntimeException("Minimum withdrawal is ₹1");
        Account account = getActiveAccount(accountId);
        if (account.getBalance().subtract(amount).compareTo(account.getMinimumBalance()) < 0)
            throw new RuntimeException("Cannot go below minimum balance of ₹" + account.getMinimumBalance());
        if (account.getWithdrawnToday().add(amount).compareTo(account.getDailyWithdrawLimit()) > 0)
            throw new RuntimeException("Daily withdrawal limit of ₹" + account.getDailyWithdrawLimit() + " exceeded");
        account.setBalance(account.getBalance().subtract(amount));
        account.setWithdrawnToday(account.getWithdrawnToday().add(amount));
        account.setLastTransactionAt(LocalDateTime.now());
        accountRepo.save(account);
        return saveTx(account, Transaction.TransactionType.WITHDRAWAL, amount, account.getBalance(), desc, channel, null);
    }

    public Transaction transfer(Long fromAccountId, String toAccountNumber, BigDecimal amount, String desc) {
        if (amount.compareTo(BigDecimal.ONE) < 0) throw new RuntimeException("Minimum transfer is ₹1");
        Account from = getActiveAccount(fromAccountId);
        Account to = accountRepo.findByAccountNumber(toAccountNumber)
            .orElseThrow(() -> new RuntimeException("Target account '" + toAccountNumber + "' not found"));
        if (to.getStatus() != Account.AccountStatus.ACTIVE)
            throw new RuntimeException("Target account is not active");
        if (from.getAccountNumber().equals(to.getAccountNumber()))
            throw new RuntimeException("Cannot transfer to the same account");
        if (from.getBalance().subtract(amount).compareTo(from.getMinimumBalance()) < 0)
            throw new RuntimeException("Insufficient balance (minimum balance: ₹" + from.getMinimumBalance() + ")");
        from.setBalance(from.getBalance().subtract(amount));
        to.setBalance(to.getBalance().add(amount));
        from.setLastTransactionAt(LocalDateTime.now());
        to.setLastTransactionAt(LocalDateTime.now());
        accountRepo.save(from); accountRepo.save(to);
        Transaction tx = saveTx(from, Transaction.TransactionType.TRANSFER, amount, from.getBalance(), desc, "NET_BANKING", toAccountNumber);
        saveTx(to, Transaction.TransactionType.DEPOSIT, amount, to.getBalance(), "Transfer from " + from.getAccountNumber(), "NET_BANKING", null);
        return tx;
    }

    public void reverseTransaction(Long txId) {
        Transaction tx = txRepo.findById(txId).orElseThrow();
        if (tx.isReversed()) throw new RuntimeException("Transaction already reversed");
        if (tx.getStatus() != Transaction.TransactionStatus.SUCCESS)
            throw new RuntimeException("Only successful transactions can be reversed");
        Account account = tx.getAccount();
        if (tx.getType() == Transaction.TransactionType.DEPOSIT) {
            if (account.getBalance().compareTo(tx.getAmount()) < 0)
                throw new RuntimeException("Insufficient balance to reverse");
            account.setBalance(account.getBalance().subtract(tx.getAmount()));
        } else if (tx.getType() == Transaction.TransactionType.WITHDRAWAL) {
            account.setBalance(account.getBalance().add(tx.getAmount()));
        }
        accountRepo.save(account);
        tx.setReversed(true);
        tx.setStatus(Transaction.TransactionStatus.REVERSED);
        txRepo.save(tx);
        saveTx(account, Transaction.TransactionType.REVERSAL, tx.getAmount(), account.getBalance(),
            "Reversal of " + tx.getTransactionId(), "SYSTEM", null);
    }

    private Transaction saveTx(Account account, Transaction.TransactionType type, BigDecimal amount,
            BigDecimal balAfter, String desc, String channel, String targetAcc) {
        return txRepo.save(Transaction.builder()
            .transactionId(AccountNumberGenerator.generateTransactionId())
            .account(account).type(type).amount(amount).balanceAfter(balAfter)
            .description(desc).channel(channel).targetAccountNumber(targetAcc)
            .status(Transaction.TransactionStatus.SUCCESS).build());
    }

    public List<Transaction> getAccountTransactions(Long accountId) {
        return txRepo.findByAccountIdOrderByCreatedAtDesc(accountId);
    }
    public List<Transaction> getAccountTransactionsPaged(Long accountId, int page, int size) {
        return txRepo.findByAccountIdOrderByCreatedAtDesc(accountId, PageRequest.of(page, size));
    }
    public List<Transaction> getTransactionsByDateRange(Long accountId, LocalDate from, LocalDate to) {
        return txRepo.findByAccountIdAndCreatedAtBetweenOrderByCreatedAtDesc(
            accountId, from.atStartOfDay(), to.plusDays(1).atStartOfDay());
    }
    public List<Transaction> getRecentTransactions() { return txRepo.findTop20ByOrderByCreatedAtDesc(); }
    public List<Transaction> getAllTransactions() { return txRepo.findAll(org.springframework.data.domain.Sort.by("createdAt").descending()); }
    public BigDecimal getTotalDeposited() { BigDecimal v = txRepo.getTotalDeposited(); return v != null ? v : BigDecimal.ZERO; }
    public BigDecimal getTotalWithdrawn() { BigDecimal v = txRepo.getTotalWithdrawn(); return v != null ? v : BigDecimal.ZERO; }
    public long countTodayTransactions() { return txRepo.countByCreatedAtAfter(LocalDateTime.now().toLocalDate().atStartOfDay()); }
    public long countAll() { return txRepo.count(); }
    public Optional<Transaction> findById(Long id) { return txRepo.findById(id); }
}
