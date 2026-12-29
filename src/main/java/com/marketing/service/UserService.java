package com.marketing.service;

import com.marketing.model.User;
import com.marketing.repository.UserRepository;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

/** Users + login (Spring Security loads users from MySQL through this class). */
@Service
public class UserService implements UserDetailsService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public UserService(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException {
        User u = userRepository.findByEmail(email.trim().toLowerCase())
                .orElseThrow(() -> new UsernameNotFoundException("User not found: " + email));
        return new org.springframework.security.core.userdetails.User(
                u.getEmail(), u.getPassword(),
                List.of(new SimpleGrantedAuthority("ROLE_" + u.getRole())));
    }

    public User register(String name, String email, String rawPassword) {
        return create(name, email, rawPassword, "MARKETING");
    }

    public User create(String name, String email, String rawPassword, String role) {
        String e = email.trim().toLowerCase();
        if (userRepository.existsByEmail(e)) {
            throw new IllegalArgumentException("This email is already registered");
        }
        User u = new User();
        u.setName(name);
        u.setEmail(e);
        u.setPassword(passwordEncoder.encode(rawPassword));
        u.setRole(role);
        u.setCreatedAt(LocalDateTime.now());
        return userRepository.save(u);
    }

    public List<User> findAll() {
        return userRepository.findAll();
    }

    public void updateRole(Long id, String role) {
        userRepository.findById(id).ifPresent(u -> {
            u.setRole(role);
            userRepository.save(u);
        });
    }

    public void delete(Long id) {
        userRepository.deleteById(id);
    }
}
