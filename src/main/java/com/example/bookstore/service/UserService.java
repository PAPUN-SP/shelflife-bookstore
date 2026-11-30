package com.example.bookstore.service;

import com.example.bookstore.dto.RegisterForm;
import com.example.bookstore.model.Role;
import com.example.bookstore.model.User;
import com.example.bookstore.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class UserService {

    private final UserRepository users;
    private final PasswordEncoder encoder;

    public boolean emailTaken(String email) {
        return users.existsByEmail(email.trim().toLowerCase());
    }

    public User register(RegisterForm form) {
        return create(form.getFullName(), form.getEmail(), form.getPassword(), Role.USER);
    }

    public User create(String fullName, String email, String rawPassword, Role role) {
        User user = new User();
        user.setFullName(fullName.trim());
        user.setEmail(email.trim().toLowerCase());
        user.setPassword(encoder.encode(rawPassword));
        user.setRole(role);
        return users.save(user);
    }

    @Transactional(readOnly = true)
    public User getByEmail(String email) {
        return users.findByEmail(email)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Unknown user"));
    }

    @Transactional(readOnly = true)
    public List<User> findAll() {
        return users.findAll();
    }

    public long count() {
        return users.count();
    }

    /** Enables or disables an account. An admin can't disable their own account. */
    public void toggleEnabled(Long id, String currentEmail) {
        User user = users.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found"));
        if (user.getEmail().equals(currentEmail)) {
            throw new IllegalStateException("You can't disable your own account.");
        }
        user.setEnabled(!user.isEnabled());
    }
}
