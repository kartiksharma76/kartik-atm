package com.kartik.atm.controller;

import com.kartik.atm.dto.*;
import com.kartik.atm.model.*;
import com.kartik.atm.service.*;
import com.kartik.atm.util.ValidationUtils;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.io.PrintWriter;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;

@Controller
public class DashboardController {
    @Autowired private UserService userService;
    @Autowired private AccountService accountService;
    @Autowired private TransactionService txService;
    @Autowired private LoanService loanService;
    @Autowired private BeneficiaryService beneficiaryService;
    @Autowired private NotificationService notifService;
    @Autowired private SupportTicketService ticketService;

    private User getUser(Authentication auth) {
        if (auth == null || !auth.isAuthenticated()
                || "anonymousUser".equals(auth.getPrincipal())) {
            throw new RuntimeException("Not authenticated");
        }
        return userService.findByUsername(auth.getName()).orElseThrow(() ->
            new RuntimeException("User not found: " + auth.getName()));
    }

    private void addCommon(Model model, User user) {
        model.addAttribute("user", user);
        model.addAttribute("unreadCount", notifService.countUnread(user.getId()));
    }

    // =================== DASHBOARD ===================
    @GetMapping({"/", "/dashboard"})
    public String dashboard(Authentication auth, Model model) {
        if (auth == null || !auth.isAuthenticated()
                || "anonymousUser".equals(auth.getPrincipal())) {
            return "redirect:/login";
        }
        User user = getUser(auth);
        userService.updateLastLogin(auth.getName());
        List<Account> accounts = accountService.findByUser(user);
        BigDecimal totalBal = accounts.stream().map(Account::getBalance).reduce(BigDecimal.ZERO, BigDecimal::add);
        List<Transaction> recentTx = accounts.isEmpty() ? List.of()
            : txService.getAccountTransactionsPaged(accounts.get(0).getId(), 0, 8);
        List<Loan> loans = loanService.getUserLoans(user.getId());
        addCommon(model, user);
        model.addAttribute("accounts", accounts);
        model.addAttribute("recentTransactions", recentTx);
        model.addAttribute("loans", loans);
        model.addAttribute("totalBalance", totalBal);
        model.addAttribute("activeLoans", loans.stream().filter(l -> l.getStatus() == Loan.LoanStatus.ACTIVE).count());
        model.addAttribute("notifications", notifService.getUnreadNotifications(user.getId()));
        model.addAttribute("totalTx", accounts.isEmpty() ? 0 : txService.getAccountTransactions(accounts.get(0).getId()).size());
        return "user/dashboard";
    }

    // =================== ACCOUNTS ===================
    @GetMapping("/accounts")
    public String accounts(Authentication auth, Model model) {
        User user = getUser(auth);
        addCommon(model, user);
        List<com.kartik.atm.model.Account> accounts = accountService.findByUser(user);
        model.addAttribute("accounts", accounts);
        java.math.BigDecimal totalBal = accounts.stream()
            .map(com.kartik.atm.model.Account::getBalance)
            .reduce(java.math.BigDecimal.ZERO, java.math.BigDecimal::add);
        model.addAttribute("totalAccountsBalance", totalBal);
        model.addAttribute("atmCardsIssued", accounts.stream().filter(com.kartik.atm.model.Account::isAtmCardIssued).count());
        return "user/accounts";
    }

    @PostMapping("/accounts/create")
    public String createAccount(Authentication auth, @RequestParam String type,
                                @RequestParam(required=false) String nomineeName,
                                @RequestParam(required=false) String nomineeRelation,
                                RedirectAttributes ra) {
        User user = getUser(auth);
        Account acc = accountService.createAccount(user, Account.AccountType.valueOf(type));
        if (nomineeName != null && !nomineeName.isBlank())
            accountService.updateNominee(acc.getId(), nomineeName, nomineeRelation);
        notifService.createNotification(user, "Account Opened! ✅",
            acc.getAccountType() + " Account " + acc.getAccountNumber() + " opened successfully.",
            Notification.NotificationType.SUCCESS);
        ra.addFlashAttribute("success", "✅ Account created! Number: " + acc.getAccountNumber());
        return "redirect:/accounts";
    }

    @PostMapping("/accounts/{id}/atm/issue")
    public String issueAtmCard(@PathVariable Long id, RedirectAttributes ra) {
        try {
            String cardNum = accountService.issueAtmCard(id);
            ra.addFlashAttribute("success", "ATM Card issued! Card Number: " + cardNum);
        } catch (Exception e) { ra.addFlashAttribute("error", e.getMessage()); }
        return "redirect:/accounts";
    }

    @PostMapping("/accounts/{id}/atm/set-pin")
    public String setAtmPin(@PathVariable Long id, @RequestParam String pin,
                            @RequestParam String confirmPin, RedirectAttributes ra) {
        if (!pin.equals(confirmPin)) { ra.addFlashAttribute("error", "PINs do not match"); return "redirect:/accounts"; }
        try {
            accountService.setAtmPin(id, pin);
            ra.addFlashAttribute("success", "ATM PIN set successfully!");
        } catch (Exception e) { ra.addFlashAttribute("error", e.getMessage()); }
        return "redirect:/accounts";
    }

    @PostMapping("/accounts/{id}/nominee")
    public String updateNominee(@PathVariable Long id, @RequestParam String nomineeName,
                                @RequestParam String nomineeRelation, RedirectAttributes ra) {
        accountService.updateNominee(id, nomineeName, nomineeRelation);
        ra.addFlashAttribute("success", "Nominee updated successfully!");
        return "redirect:/accounts";
    }

    // =================== TRANSACTIONS ===================
    @GetMapping("/transactions")
    public String transactions(Authentication auth,
                               @RequestParam(required=false) Long accountId,
                               @RequestParam(required=false) String fromDate,
                               @RequestParam(required=false) String toDate,
                               @RequestParam(required=false) String type,
                               Model model) {
        User user = getUser(auth);
        List<Account> accounts = accountService.findByUser(user);
        Long selId = accountId != null ? accountId : (accounts.isEmpty() ? null : accounts.get(0).getId());
        List<Transaction> transactions = null;
        if (selId != null) {
            if (fromDate != null && !fromDate.isBlank() && toDate != null && !toDate.isBlank()) {
                transactions = txService.getTransactionsByDateRange(selId,
                    LocalDate.parse(fromDate), LocalDate.parse(toDate));
            } else {
                transactions = txService.getAccountTransactions(selId);
            }
            if (type != null && !type.isBlank() && !type.equals("ALL"))
                transactions = transactions.stream()
                    .filter(t -> t.getType().name().equals(type)).toList();
        }
        addCommon(model, user);
        model.addAttribute("accounts", accounts);
        model.addAttribute("selectedAccountId", selId);
        model.addAttribute("beneficiaries", beneficiaryService.getActiveBeneficiaries(user.getId()));
        model.addAttribute("transactions", transactions);
        model.addAttribute("fromDate", fromDate);
        model.addAttribute("toDate", toDate);
        model.addAttribute("selectedType", type);
        model.addAttribute("txTypes", Transaction.TransactionType.values());
        return "user/transactions";
    }

    @GetMapping("/transactions/statement")
    public void downloadStatement(Authentication auth,
                                   @RequestParam Long accountId,
                                   @RequestParam(defaultValue="") String fromDate,
                                   @RequestParam(defaultValue="") String toDate,
                                   HttpServletResponse response) throws Exception {
        User user = getUser(auth);
        Account acc = accountService.findById(accountId).orElseThrow();
        List<Transaction> txList;
        if (!fromDate.isBlank() && !toDate.isBlank())
            txList = txService.getTransactionsByDateRange(accountId, LocalDate.parse(fromDate), LocalDate.parse(toDate));
        else
            txList = txService.getAccountTransactions(accountId);

        response.setContentType("text/csv");
        response.setHeader(HttpHeaders.CONTENT_DISPOSITION,
            "attachment; filename=\"statement_" + acc.getAccountNumber() + "_" + LocalDate.now() + ".csv\"");
        PrintWriter writer = response.getWriter();
        writer.println("KartikATM Bank - Account Statement");
        writer.println("Account Number:," + acc.getAccountNumber());
        writer.println("Account Type:," + acc.getAccountType());
        writer.println("Account Holder:," + user.getFullName());
        writer.println("Generated On:," + LocalDate.now().format(DateTimeFormatter.ofPattern("dd-MM-yyyy")));
        writer.println("");
        writer.println("Transaction ID,Date,Type,Description,Debit,Credit,Balance,Channel,Status");
        for (Transaction tx : txList) {
            String debit = (tx.getType() == Transaction.TransactionType.WITHDRAWAL ||
                tx.getType() == Transaction.TransactionType.TRANSFER ||
                tx.getType() == Transaction.TransactionType.PAYMENT ||
                tx.getType() == Transaction.TransactionType.CHARGE)
                ? tx.getAmount().toString() : "";
            String credit = (tx.getType() == Transaction.TransactionType.DEPOSIT ||
                tx.getType() == Transaction.TransactionType.REFUND ||
                tx.getType() == Transaction.TransactionType.INTEREST)
                ? tx.getAmount().toString() : "";
            writer.println(
                tx.getTransactionId() + "," +
                (tx.getCreatedAt() != null ? tx.getCreatedAt().format(DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm")) : "") + "," +
                tx.getType() + "," +
                "\"" + (tx.getDescription() != null ? tx.getDescription().replace("\"","'") : "") + "\"," +
                debit + "," + credit + "," +
                (tx.getBalanceAfter() != null ? tx.getBalanceAfter() : "") + "," +
                (tx.getChannel() != null ? tx.getChannel() : "") + "," +
                tx.getStatus()
            );
        }
        writer.flush();
    }

    @PostMapping("/transactions/deposit")
    public String deposit(Authentication auth,
                          @RequestParam(required=false) Long accountId,
                          @RequestParam BigDecimal amount,
                          @RequestParam(required=false, defaultValue="Cash Deposit") String description,
                          RedirectAttributes ra) {
        if (accountId == null) {
            ra.addFlashAttribute("error", "❌ Please select an account first.");
            return "redirect:/accounts";
        }
        User user = getUser(auth);
        try {
            Transaction tx = txService.deposit(accountId, amount, description, "NET_BANKING");
            notifService.createNotification(user, "💰 Money Deposited",
                "₹" + String.format("%,.2f", amount) + " deposited. TxnID: " + tx.getTransactionId(),
                Notification.NotificationType.SUCCESS);
            ra.addFlashAttribute("success", "✅ ₹" + String.format("%,.2f", amount) + " deposited! TxnID: " + tx.getTransactionId());
        } catch (Exception e) { ra.addFlashAttribute("error", "❌ " + e.getMessage()); }
        return "redirect:/transactions";
    }

    @PostMapping("/transactions/withdraw")
    public String withdraw(Authentication auth,
                           @RequestParam(required=false) Long accountId,
                           @RequestParam BigDecimal amount,
                           @RequestParam(required=false, defaultValue="ATM Withdrawal") String description,
                           RedirectAttributes ra) {
        if (accountId == null) {
            ra.addFlashAttribute("error", "❌ Please select an account first.");
            return "redirect:/accounts";
        }
        User user = getUser(auth);
        try {
            Transaction tx = txService.withdraw(accountId, amount, description, "NET_BANKING");
            notifService.createNotification(user, "💸 Cash Withdrawn",
                "₹" + String.format("%,.2f", amount) + " withdrawn. TxnID: " + tx.getTransactionId(),
                Notification.NotificationType.WARNING);
            ra.addFlashAttribute("success", "✅ ₹" + String.format("%,.2f", amount) + " withdrawn! TxnID: " + tx.getTransactionId());
        } catch (Exception e) { ra.addFlashAttribute("error", "❌ " + e.getMessage()); }
        return "redirect:/transactions";
    }

    @PostMapping("/transactions/transfer")
    public String transfer(Authentication auth,
                           @RequestParam(required=false) Long fromAccountId,
                           @RequestParam String toAccountNumber,
                           @RequestParam BigDecimal amount,
                           @RequestParam(required=false, defaultValue="Fund Transfer") String description,
                           RedirectAttributes ra) {
        if (fromAccountId == null) {
            ra.addFlashAttribute("error", "❌ Please select a source account first.");
            return "redirect:/accounts";
        }
        User user = getUser(auth);
        try {
            Transaction tx = txService.transfer(fromAccountId, toAccountNumber, amount, description);
            notifService.createNotification(user, "🔄 Transfer Successful",
                "₹" + String.format("%,.2f", amount) + " sent to " + toAccountNumber + ". TxnID: " + tx.getTransactionId(),
                Notification.NotificationType.SUCCESS);
            ra.addFlashAttribute("success", "✅ ₹" + String.format("%,.2f", amount) + " transferred! TxnID: " + tx.getTransactionId());
        } catch (Exception e) { ra.addFlashAttribute("error", "❌ " + e.getMessage()); }
        return "redirect:/transactions";
    }

    // =================== LOANS ===================
    @GetMapping("/loans")
    public String loans(Authentication auth, Model model) {
        User user = getUser(auth);
        addCommon(model, user);
        List<Loan> loans = loanService.getUserLoans(user.getId());
        model.addAttribute("loans", loans);
        model.addAttribute("loanTypes", Loan.LoanType.values());
        model.addAttribute("activeLoansCount",  loans.stream().filter(l -> l.getStatus() == Loan.LoanStatus.ACTIVE).count());
        model.addAttribute("pendingLoansCount", loans.stream().filter(l -> l.getStatus() == Loan.LoanStatus.PENDING).count());
        return "user/loans";
    }

    @PostMapping("/loans/apply")
    public String applyLoan(Authentication auth,
                            @Valid @ModelAttribute LoanRequest req,
                            BindingResult bindingResult,
                            RedirectAttributes ra) {
        if (bindingResult.hasErrors()) {
            ra.addFlashAttribute("error", "❌ " + bindingResult.getAllErrors().get(0).getDefaultMessage());
            return "redirect:/loans";
        }
        User user = getUser(auth);
        try {
            Loan loan = loanService.applyLoan(user, req.getLoanType(), req.getPrincipalAmount(),
                    req.getTenureMonths(), req.getPurpose());
            notifService.createNotification(user, "📄 Loan Application Submitted",
                req.getLoanType() + " loan of ₹" + String.format("%,.0f", req.getPrincipalAmount())
                    + " submitted. ID: " + loan.getLoanNumber(),
                Notification.NotificationType.INFO);
            ra.addFlashAttribute("success", "✅ Application submitted! ID: " + loan.getLoanNumber()
                    + " | EMI: ₹" + String.format("%,.2f", loan.getEmiAmount()));
        } catch (Exception e) { ra.addFlashAttribute("error", "❌ " + e.getMessage()); }
        return "redirect:/loans";
    }

    // =================== BENEFICIARIES ===================
    @GetMapping("/beneficiaries")
    public String beneficiaries(Authentication auth, Model model) {
        User user = getUser(auth);
        addCommon(model, user);
        model.addAttribute("beneficiaries", beneficiaryService.getActiveBeneficiaries(user.getId()));
        model.addAttribute("accounts", accountService.findByUser(user));
        return "user/beneficiaries";
    }

    @PostMapping("/beneficiaries/add")
    public String addBeneficiary(Authentication auth,
                                  @Valid @ModelAttribute BeneficiaryRequest req,
                                  BindingResult bindingResult,
                                  RedirectAttributes ra) {
        if (bindingResult.hasErrors()) {
            ra.addFlashAttribute("error", "❌ " + bindingResult.getAllErrors().get(0).getDefaultMessage());
            return "redirect:/beneficiaries";
        }
        if (!ValidationUtils.isValidIfsc(req.getIfscCode())) {
            ra.addFlashAttribute("error", "❌ Invalid IFSC code format.");
            return "redirect:/beneficiaries";
        }
        User user = getUser(auth);
        try {
            String nick = (req.getNickname() == null || req.getNickname().isBlank()) ? req.getName() : req.getNickname();
            beneficiaryService.addBeneficiary(user, req.getName(), req.getAccountNumber(),
                    req.getBankName(), req.getIfscCode(), nick);
            ra.addFlashAttribute("success", "✅ Beneficiary '" + req.getName() + "' added successfully!");
        } catch (Exception e) { ra.addFlashAttribute("error", "❌ " + e.getMessage()); }
        return "redirect:/beneficiaries";
    }

    @PostMapping("/beneficiaries/{id}/delete")
    public String deleteBeneficiary(@PathVariable Long id, RedirectAttributes ra) {
        beneficiaryService.deleteBeneficiary(id);
        ra.addFlashAttribute("success", "Beneficiary removed.");
        return "redirect:/beneficiaries";
    }

    // =================== SUPPORT ===================
    @GetMapping("/support")
    public String support(Authentication auth, Model model) {
        User user = getUser(auth);
        addCommon(model, user);
        model.addAttribute("tickets", ticketService.getUserTickets(user.getId()));
        model.addAttribute("categories", SupportTicket.TicketCategory.values());
        model.addAttribute("priorities", SupportTicket.TicketPriority.values());
        return "user/support";
    }

    @PostMapping("/support/create")
    public String createTicket(Authentication auth,
                               @Valid @ModelAttribute SupportTicketRequest req,
                               BindingResult bindingResult,
                               RedirectAttributes ra) {
        if (bindingResult.hasErrors()) {
            ra.addFlashAttribute("error", "❌ " + bindingResult.getAllErrors().get(0).getDefaultMessage());
            return "redirect:/support";
        }
        User user = getUser(auth);
        try {
            SupportTicket t = ticketService.createTicket(user, req.getSubject(), req.getDescription(),
                    req.getCategory(), req.getPriority());
            ra.addFlashAttribute("success", "✅ Ticket created! ID: " + t.getTicketNumber());
        } catch (Exception e) { ra.addFlashAttribute("error", e.getMessage()); }
        return "redirect:/support";
    }

    // =================== NOTIFICATIONS ===================
    @GetMapping("/notifications")
    public String notifications(Authentication auth, Model model) {
        User user = getUser(auth);
        addCommon(model, user);
        List<Notification> notifs = notifService.getUserNotifications(user.getId());
        model.addAttribute("notifications", notifs);
        model.addAttribute("successNotifCount", notifs.stream().filter(n -> n.getType() == Notification.NotificationType.SUCCESS).count());
        model.addAttribute("warningNotifCount", notifs.stream().filter(n -> n.getType() == Notification.NotificationType.WARNING).count());
        return "user/notifications";
    }

    @PostMapping("/notifications/mark-all-read")
    public String markAllRead(Authentication auth, RedirectAttributes ra) {
        notifService.markAllRead(getUser(auth).getId());
        ra.addFlashAttribute("success", "All notifications marked as read.");
        return "redirect:/notifications";
    }

    // =================== PROFILE ===================
    @GetMapping("/profile")
    public String profile(Authentication auth, Model model) {
        User user = getUser(auth);
        addCommon(model, user);
        model.addAttribute("accounts", accountService.findByUser(user));
        model.addAttribute("loans", loanService.getUserLoans(user.getId()));
        return "user/profile";
    }

    @PostMapping("/profile/update")
    public String updateProfile(Authentication auth,
                                @Valid @ModelAttribute ProfileUpdateRequest req,
                                BindingResult bindingResult,
                                RedirectAttributes ra) {
        if (bindingResult.hasErrors()) {
            ra.addFlashAttribute("error", "❌ " + bindingResult.getAllErrors().get(0).getDefaultMessage());
            return "redirect:/profile";
        }
        User user = getUser(auth);
        user.setFullName(req.getFullName());
        user.setPhone(req.getPhone());
        user.setAddress(req.getAddress());
        if (req.getAadhaarNumber() != null) user.setAadhaarNumber(req.getAadhaarNumber());
        if (req.getPanNumber() != null)     user.setPanNumber(req.getPanNumber());
        if (req.getSecurityQuestion() != null) user.setSecurityQuestion(req.getSecurityQuestion());
        if (req.getSecurityAnswer() != null)   user.setSecurityAnswer(req.getSecurityAnswer());
        userService.updateUser(user);
        ra.addFlashAttribute("success", "✅ Profile updated successfully!");
        return "redirect:/profile";
    }

    @PostMapping("/profile/change-password")
    public String changePassword(Authentication auth,
                                 @Valid @ModelAttribute ChangePasswordRequest req,
                                 BindingResult bindingResult,
                                 RedirectAttributes ra) {
        if (bindingResult.hasErrors()) {
            ra.addFlashAttribute("error", "❌ " + bindingResult.getAllErrors().get(0).getDefaultMessage());
            return "redirect:/profile";
        }
        if (!ValidationUtils.passwordsMatch(req.getNewPassword(), req.getConfirmPassword())) {
            ra.addFlashAttribute("error", "❌ New passwords do not match.");
            return "redirect:/profile";
        }
        boolean changed = userService.changePassword(auth.getName(), req.getCurrentPassword(), req.getNewPassword());
        if (changed) ra.addFlashAttribute("success", "✅ Password changed successfully!");
        else         ra.addFlashAttribute("error",   "❌ Current password is incorrect.");
        return "redirect:/profile";
    }
}
