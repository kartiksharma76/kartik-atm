package com.kartik.atm.service;
import com.kartik.atm.model.SupportTicket;
import com.kartik.atm.util.AccountNumberGenerator;
import com.kartik.atm.model.User;
import com.kartik.atm.repository.SupportTicketRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

@Service @Transactional
public class SupportTicketService {
    @Autowired private SupportTicketRepository repo;

    public SupportTicket createTicket(User user, String subject, String description,
                                       SupportTicket.TicketCategory category,
                                       SupportTicket.TicketPriority priority) {
        return repo.save(SupportTicket.builder()
            .ticketNumber(AccountNumberGenerator.generateTicketNumber())
            .user(user).subject(subject).description(description)
            .category(category).priority(priority)
            .status(SupportTicket.TicketStatus.OPEN).build());
    }

    public List<SupportTicket> getUserTickets(Long userId) {
        return repo.findByUserIdOrderByCreatedAtDesc(userId);
    }

    public List<SupportTicket> getAllTickets() {
        return repo.findAllByOrderByCreatedAtDesc();
    }

    public List<SupportTicket> getOpenTickets() {
        return repo.findByStatusOrderByCreatedAtDesc(SupportTicket.TicketStatus.OPEN);
    }

    public SupportTicket respondToTicket(Long id, String response) {
        SupportTicket t = repo.findById(id).orElseThrow();
        t.setAdminResponse(response);
        t.setStatus(SupportTicket.TicketStatus.RESOLVED);
        return repo.save(t);
    }

    public SupportTicket updateStatus(Long id, SupportTicket.TicketStatus status) {
        SupportTicket t = repo.findById(id).orElseThrow();
        t.setStatus(status);
        return repo.save(t);
    }

    public long countOpen() { return repo.countByStatus(SupportTicket.TicketStatus.OPEN); }
    public long countAll() { return repo.count(); }
}
