package com.sara.service;

import com.sara.entity.User;
import com.sara.repository.UserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;
import java.util.Optional;
import java.util.Objects;

@Service
@Transactional
public class UserService {
    
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    
    public UserService(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }
    
    public User saveUser(User user) {
        Objects.requireNonNull(user, "user must not be null");
        user.setPassword(passwordEncoder.encode(user.getPassword()));
        
        // Only volunteers need admin verification; others are auto-verified
        if (user.getRole() != User.UserRole.VOLUNTEER) {
            user.setVerified(true);
        }
        
        return userRepository.save(user);
    }
    
    public Optional<User> findByUsername(String username) {
        return userRepository.findByUsername(username);
    }
    
    public Optional<User> findByEmail(String email) {
        return userRepository.findByEmail(email);
    }
    
    public Optional<User> findById(Long id) {
        Objects.requireNonNull(id, "id must not be null");
        return userRepository.findById(id);
    }
    
    public List<User> findAllUsers() {
        return userRepository.findAll();
    }
    
    public List<User> findByRole(User.UserRole role) {
        return userRepository.findByRole(role);
    }
    
    public List<User> findActiveUsers() {
        return userRepository.findByEnabledTrue();
    }
    
    public boolean existsByUsername(String username) {
        return userRepository.existsByUsername(username);
    }
    
    public boolean existsByEmail(String email) {
        return userRepository.existsByEmail(email);
    }
    
    public User updateUser(User user) {
        Objects.requireNonNull(user, "user must not be null");
        return userRepository.save(user);
    }
    
    public void deleteUser(Long id) {
        Objects.requireNonNull(id, "id must not be null");
        userRepository.deleteById(id);
    }
    
    public void toggleUserStatus(Long id) {
        Objects.requireNonNull(id, "id must not be null");
        Optional<User> userOpt = userRepository.findById(id);
        if (userOpt.isPresent()) {
            User user = userOpt.get();
            user.setEnabled(!user.isEnabled());
            userRepository.save(user);
        }
    }
    
    public long getTotalUsersCount() {
        return userRepository.count();
    }
    
    public long getUsersCountByRole(User.UserRole role) {
        return userRepository.findByRole(role).size();
    }
    
    public void verifyVolunteer(Long id) {
        Objects.requireNonNull(id, "id must not be null");
        Optional<User> userOpt = userRepository.findById(id);
        if (userOpt.isPresent()) {
            User user = userOpt.get();
            if (user.getRole() == User.UserRole.VOLUNTEER) {
                user.setVerified(true);
                userRepository.save(user);
            }
        }
    }
    
    public List<User> findUnverifiedVolunteers() {
        return userRepository.findByRole(User.UserRole.VOLUNTEER).stream()
            .filter(user -> !user.isVerified())
            .toList();
    }
}