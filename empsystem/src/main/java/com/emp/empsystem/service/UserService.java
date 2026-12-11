
package com.emp.empsystem.service;

import java.util.List;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.emp.empsystem.entity.User;
import com.emp.empsystem.repository.UserRepository;
import com.emp.empsystem.repository.TicketRepository;

@Service
public class UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final TicketRepository ticketRepository;

    public UserService(
            UserRepository userRepository,
            PasswordEncoder passwordEncoder,
            TicketRepository ticketRepository) {

        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.ticketRepository = ticketRepository;
    }

    // Get all users
    public List<User> getAllUsers() {
        return userRepository.findAll();
    }

    // Register a regular employee
    public User addEmployee(String username, String password) {
        return addUser(username, password, "EMPLOYEE");
    }

    // Register an IT support employee
    public User addITSupport(String username, String password) {
        return addUser(username, password, "IT_SUPPORT");
    }

    // Common method to create users
    private User addUser(String username, String password, String role) {

        if (username == null || username.trim().isEmpty()) {
            throw new RuntimeException("Username is required");
        }

        if (password == null || password.trim().isEmpty()) {
            throw new RuntimeException("Password is required");
        }

        username = username.trim();

        if (userRepository.existsByUsername(username)) {
            throw new RuntimeException("Username already exists");
        }

        User user = new User();

        user.setUsername(username);
        user.setPassword(passwordEncoder.encode(password));
        user.setRole(role);

        return userRepository.save(user);
    }

    // Delete employee or IT Support account
    @Transactional
    public void deleteUser(Long userId) {

        User user = userRepository.findById(userId)
                .orElseThrow(() ->
                        new RuntimeException("User account not found"));

        String role = user.getRole();
        String username = user.getUsername();

        // Prevent Admin deletion
        if ("ADMIN".equals(role)) {
            throw new RuntimeException(
                    "Admin accounts cannot be deleted.");
        }

        // Allow deletion only for employee roles
        if (!"EMPLOYEE".equals(role) && !"IT_SUPPORT".equals(role)) {
            throw new RuntimeException(
                    "Invalid user role. Account cannot be deleted.");
        }

        // Unassign tickets belonging to IT Support staff
        if ("IT_SUPPORT".equals(role)) {
            ticketRepository.unassignTicketsByUsername(username);
        }

        // Delete the user account
        userRepository.delete(user);
    }
}
