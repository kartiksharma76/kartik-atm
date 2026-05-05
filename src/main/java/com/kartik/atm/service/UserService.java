package com.kartik.atm.service;

import com.kartik.atm.dto.RegisterRequest;
import com.kartik.atm.model.User;
import com.kartik.atm.repository.UserRepository;
import com.kartik.atm.util.ValidationUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
@Transactional
public class UserService {

    @Autowired private UserRepository repo;
    @Autowired private PasswordEncoder passwordEncoder;

    // ─── Registration ────────────────────────────────────────────────────────

    /**
     * Registers a new user from a fully constructed {@link User} entity.
     * The plain-text password must be set; this method encodes it.
     */
    public User registerUser(User user) {
        validateNewUser(user.getUsername(), user.getEmail());
        user.setPassword(passwordEncoder.encode(user.getPassword()));
        user.setRole(User.Role.USER);
        user.setStatus(User.UserStatus.ACTIVE);
        return repo.save(user);
    }

    /**
     * Registers a new user from a {@link RegisterRequest} DTO.
     * Validates uniqueness, encodes the password, and sets defaults.
     */
    public User registerUser(RegisterRequest req) {
        validateNewUser(req.getUsername(), req.getEmail());
        if (!ValidationUtils.passwordsMatch(req.getPassword(), req.getConfirmPassword()))
            throw new RuntimeException("Passwords do not match.");

        User user = User.builder()
                .username(req.getUsername())
                .password(passwordEncoder.encode(req.getPassword()))
                .email(req.getEmail())
                .fullName(req.getFullName())
                .phone(req.getPhone())
                .address(req.getAddress())
                .aadhaarNumber(req.getAadhaarNumber())
                .panNumber(req.getPanNumber())
                .securityQuestion(req.getSecurityQuestion())
                .securityAnswer(req.getSecurityAnswer())
                .role(User.Role.USER)
                .status(User.UserStatus.ACTIVE)
                .build();
        return repo.save(user);
    }

    private void validateNewUser(String username, String email) {
        if (repo.existsByUsername(username))
            throw new RuntimeException("Username '" + username + "' is already taken.");
        if (repo.existsByEmail(email))
            throw new RuntimeException("Email '" + email + "' is already registered.");
    }

    // ─── Queries ─────────────────────────────────────────────────────────────

    public Optional<User> findByUsername(String username) { return repo.findByUsername(username); }
    public Optional<User> findById(Long id)               { return repo.findById(id); }
    public Optional<User> findByEmail(String email)       { return repo.findByEmail(email); }
    public List<User> findAll()                           { return repo.findAll(); }
    public List<User> searchUsers(String kw)              { return repo.searchUsers(kw); }
    public long countAll()                                { return repo.count(); }
    public long countActiveUsers()                        { return repo.countActiveUsers(); }

    // ─── Updates ─────────────────────────────────────────────────────────────

    public User updateUser(User user)  { return repo.save(user); }

    public void blockUser(Long id) {
        repo.findById(id).ifPresent(u -> { u.setStatus(User.UserStatus.BLOCKED); repo.save(u); });
    }

    public void activateUser(Long id) {
        repo.findById(id).ifPresent(u -> { u.setStatus(User.UserStatus.ACTIVE); repo.save(u); });
    }

    public void updateLastLogin(String username) {
        repo.findByUsername(username).ifPresent(u -> { u.setLastLogin(LocalDateTime.now()); repo.save(u); });
    }

    /**
     * Changes the password after verifying the current one.
     *
     * @return {@code true} if successful, {@code false} if the current password was wrong.
     */
    public boolean changePassword(String username, String currentPass, String newPass) {
        if (!ValidationUtils.notBlank(newPass) || newPass.length() < 6)
            throw new RuntimeException("New password must be at least 6 characters.");
        User user = repo.findByUsername(username).orElseThrow();
        if (!passwordEncoder.matches(currentPass, user.getPassword())) return false;
        user.setPassword(passwordEncoder.encode(newPass));
        repo.save(user);
        return true;
    }

    // ─── Existence checks ────────────────────────────────────────────────────

    public boolean existsByUsername(String username) { return repo.existsByUsername(username); }
    public boolean existsByEmail(String email)       { return repo.existsByEmail(email); }
}
