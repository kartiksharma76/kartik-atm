package com.kartik.atm.service;
import com.kartik.atm.model.Notification;
import com.kartik.atm.model.User;
import com.kartik.atm.repository.NotificationRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

@Service @Transactional
public class NotificationService {
    @Autowired private NotificationRepository repo;

    public Notification createNotification(User user, String title, String message, Notification.NotificationType type) {
        return repo.save(Notification.builder()
            .user(user).title(title).message(message).type(type).isRead(false).build());
    }

    public List<Notification> getUserNotifications(Long userId) {
        return repo.findByUserIdOrderByCreatedAtDesc(userId);
    }

    public List<Notification> getUnreadNotifications(Long userId) {
        return repo.findByUserIdAndIsReadFalseOrderByCreatedAtDesc(userId);
    }

    public long countUnread(Long userId) {
        return repo.countByUserIdAndIsReadFalse(userId);
    }

    public void markAsRead(Long id) {
        repo.findById(id).ifPresent(n -> { n.setRead(true); repo.save(n); });
    }

    public void markAllRead(Long userId) {
        repo.findByUserIdAndIsReadFalseOrderByCreatedAtDesc(userId)
            .forEach(n -> { n.setRead(true); repo.save(n); });
    }

    public void deleteNotification(Long id) { repo.deleteById(id); }
    public long countAll() { return repo.count(); }
}
