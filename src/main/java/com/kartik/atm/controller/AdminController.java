package com.kartik.atm.controller;

import com.kartik.atm.model.*;
import com.kartik.atm.service.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.math.BigDecimal;

@Controller
@RequestMapping("/admin")
@PreAuthorize("hasRole('ADMIN')")
public class AdminController {
    @Autowired private UserService userService;
    @Autowired private AccountService accountService;
    @Autowired private TransactionService txService;
    @Autowired private LoanService loanService;
    @Autowired private SupportTicketService ticketService;
    @Autowired private NotificationService notifService;
    @Autowired private BeneficiaryService beneficiaryService;

    @GetMapping({"", "/", "/dashboard"})
    public String dashboard(Model model) {
        model.addAttribute("totalUsers",       userService.countAll());
        model.addAttribute("activeUsers",      userService.countActiveUsers());
        model.addAttribute("totalAccounts",    accountService.countAll());
        model.addAttribute("totalTransactions",txService.countAll());
        model.addAttribute("todayTransactions",txService.countTodayTransactions());
        model.addAttribute("totalDeposits",    accountService.getTotalDeposits());
        model.addAttribute("totalDeposited",   txService.getTotalDeposited());
        model.addAttribute("totalWithdrawn",   txService.getTotalWithdrawn());
        model.addAttribute("pendingLoans",     loanService.getPendingLoans().size());
        model.addAttribute("openTickets",      ticketService.countOpen());
        model.addAttribute("recentTransactions", txService.getRecentTransactions());
        model.addAttribute("pendingLoanList",  loanService.getPendingLoans());
        model.addAttribute("openTicketList",   ticketService.getOpenTickets());
        return "admin/dashboard";
    }

    // ===== USERS =====
    @GetMapping("/users")
    public String users(@RequestParam(required = false) String search, Model model) {
        model.addAttribute("users",  search != null && !search.isBlank()
            ? userService.searchUsers(search) : userService.findAll());
        model.addAttribute("search", search);
        model.addAttribute("totalUsers", userService.countAll());
        model.addAttribute("activeUsers", userService.countActiveUsers());
        return "admin/users";
    }

    @GetMapping("/users/{id}")
    public String userDetail(@PathVariable Long id, Model model) {
        User user = userService.findById(id).orElseThrow();
        model.addAttribute("user", user);
        model.addAttribute("accounts",     accountService.findByUserId(id));
        model.addAttribute("loans",        loanService.getUserLoans(id));
        model.addAttribute("tickets",      ticketService.getUserTickets(id));
        model.addAttribute("notifications",notifService.getUserNotifications(id));
        return "admin/user-detail";
    }

    @PostMapping("/users/{id}/block")
    public String blockUser(@PathVariable Long id, RedirectAttributes ra) {
        userService.blockUser(id);
        ra.addFlashAttribute("success", "User blocked successfully.");
        return "redirect:/admin/users";
    }

    @PostMapping("/users/{id}/activate")
    public String activateUser(@PathVariable Long id, RedirectAttributes ra) {
        userService.activateUser(id);
        ra.addFlashAttribute("success", "User activated successfully.");
        return "redirect:/admin/users";
    }

    @PostMapping("/users/{id}/change-role")
    public String changeRole(@PathVariable Long id, @RequestParam String role, RedirectAttributes ra) {
        userService.findById(id).ifPresent(u -> {
            u.setRole(User.Role.valueOf(role));
            userService.updateUser(u);
        });
        ra.addFlashAttribute("success", "User role updated.");
        return "redirect:/admin/users/" + id;
    }

    // ===== ACCOUNTS =====
    @GetMapping("/accounts")
    public String accounts(@RequestParam(required=false) String search, Model model) {
        java.util.List<com.kartik.atm.model.Account> allAccounts = accountService.findAll();
        model.addAttribute("accounts",             allAccounts);
        model.addAttribute("totalBalance",         accountService.getTotalDeposits());
        model.addAttribute("activeAccountsCount",  allAccounts.stream().filter(a -> a.getStatus() == com.kartik.atm.model.Account.AccountStatus.ACTIVE).count());
        model.addAttribute("frozenAccountsCount",  allAccounts.stream().filter(a -> a.getStatus() == com.kartik.atm.model.Account.AccountStatus.FROZEN).count());
        return "admin/accounts";
    }

    @PostMapping("/accounts/{id}/freeze")
    public String freezeAccount(@PathVariable Long id, RedirectAttributes ra) {
        accountService.findById(id).ifPresent(a -> {
            a.setStatus(Account.AccountStatus.FROZEN);
            accountService.save(a);
        });
        ra.addFlashAttribute("success", "Account frozen.");
        return "redirect:/admin/accounts";
    }

    @PostMapping("/accounts/{id}/activate")
    public String activateAccount(@PathVariable Long id, RedirectAttributes ra) {
        accountService.findById(id).ifPresent(a -> {
            a.setStatus(Account.AccountStatus.ACTIVE);
            accountService.save(a);
        });
        ra.addFlashAttribute("success", "Account activated.");
        return "redirect:/admin/accounts";
    }

    // ===== TRANSACTIONS =====
    @GetMapping("/transactions")
    public String transactions(Model model) {
        model.addAttribute("transactions",   txService.getRecentTransactions());
        model.addAttribute("totalDeposited", txService.getTotalDeposited());
        model.addAttribute("totalWithdrawn", txService.getTotalWithdrawn());
        BigDecimal dep = txService.getTotalDeposited();
        BigDecimal wit = txService.getTotalWithdrawn();
        model.addAttribute("netBalance", dep.subtract(wit));
        return "admin/transactions";
    }

    // ===== LOANS =====
    @GetMapping("/loans")
    public String loans(Model model) {
        java.util.List<com.kartik.atm.model.Loan> allLoans = loanService.getAllLoans();
        model.addAttribute("loans",             allLoans);
        model.addAttribute("pendingLoans",      loanService.getPendingLoans());
        model.addAttribute("pendingCount",      loanService.getPendingLoans().size());
        model.addAttribute("activeLoansCount",  allLoans.stream().filter(l -> l.getStatus() == com.kartik.atm.model.Loan.LoanStatus.ACTIVE).count());
        model.addAttribute("rejectedLoansCount",allLoans.stream().filter(l -> l.getStatus() == com.kartik.atm.model.Loan.LoanStatus.REJECTED).count());
        return "admin/loans";
    }

    @PostMapping("/loans/{id}/approve")
    public String approveLoan(@PathVariable Long id, Authentication auth, RedirectAttributes ra) {
        loanService.approveLoan(id, auth.getName());
        ra.addFlashAttribute("success", "Loan approved successfully.");
        return "redirect:/admin/loans";
    }

    @PostMapping("/loans/{id}/reject")
    public String rejectLoan(@PathVariable Long id, RedirectAttributes ra) {
        loanService.rejectLoan(id);
        ra.addFlashAttribute("success", "Loan application rejected.");
        return "redirect:/admin/loans";
    }

    // ===== SUPPORT TICKETS =====
    @GetMapping("/support")
    public String support(Model model) {
        model.addAttribute("tickets",    ticketService.getAllTickets());
        model.addAttribute("openCount",  ticketService.countOpen());
        model.addAttribute("totalCount", ticketService.countAll());
        return "admin/support";
    }

    @PostMapping("/support/{id}/respond")
    public String respondTicket(@PathVariable Long id, @RequestParam String response, RedirectAttributes ra) {
        ticketService.respondToTicket(id, response);
        ra.addFlashAttribute("success", "Response sent and ticket resolved.");
        return "redirect:/admin/support";
    }

    @PostMapping("/support/{id}/status")
    public String updateTicketStatus(@PathVariable Long id, @RequestParam String status, RedirectAttributes ra) {
        ticketService.updateStatus(id, SupportTicket.TicketStatus.valueOf(status));
        ra.addFlashAttribute("success", "Ticket status updated.");
        return "redirect:/admin/support";
    }
}
