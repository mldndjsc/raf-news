package org.raflab.backendprojekat.service;

import org.raflab.backendprojekat.dtos.request.LoginRequest;
import org.raflab.backendprojekat.dtos.request.UserRequest;
import org.raflab.backendprojekat.dtos.response.PageResponse;
import org.raflab.backendprojekat.dtos.response.UserResponse;
import org.raflab.backendprojekat.model.User;
import org.raflab.backendprojekat.repository.user.UserRepository;

import javax.inject.Inject;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.List;
import java.util.stream.Collectors;

public class UserService {

    @Inject
    private UserRepository userRepository;

    private static final int PAGE_SIZE = 10;

    public UserResponse create(UserRequest request) {
        if (userRepository.findByEmail(request.getEmail()) != null) {
            throw new IllegalArgumentException("Korisnik sa email adresom '" + request.getEmail() + "' već postoji");
        }

        User user = new User();
        user.setFirstName(request.getFirstName());
        user.setLastName(request.getLastName());
        user.setEmail(request.getEmail());
        user.setPasswordHash(hashPassword(request.getPassword()));
        user.setRole(request.getRole());
        user.setStatus(User.Status.ACTIVE);

        return new UserResponse(userRepository.create(user));
    }

    public UserResponse findById(Long id) {
        User user = userRepository.findById(id);
        if (user == null) {
            throw new IllegalArgumentException("Korisnik sa ID-em " + id + " ne postoji");
        }
        return new UserResponse(user);
    }

    public PageResponse<UserResponse> findAll(int page) {
        List<UserResponse> users = userRepository.findAll(page, PAGE_SIZE)
                .stream()
                .map(UserResponse::new)
                .collect(Collectors.toList());
        int total = userRepository.countAll();
        return new PageResponse<>(users, page, PAGE_SIZE, total);
    }

    public UserResponse update(Long id, UserRequest request) {
        User existing = userRepository.findById(id);
        if (existing == null) {
            throw new IllegalArgumentException("Korisnik sa ID-em " + id + " ne postoji");
        }

        // Provera unique email ako se menja
        User byEmail = userRepository.findByEmail(request.getEmail());
        if (byEmail != null && !byEmail.getId().equals(id)) {
            throw new IllegalArgumentException("Korisnik sa email adresom '" + request.getEmail() + "' već postoji");
        }

        existing.setFirstName(request.getFirstName());
        existing.setLastName(request.getLastName());
        existing.setEmail(request.getEmail());
        existing.setRole(request.getRole());

        return new UserResponse(userRepository.update(existing));
    }

    public UserResponse updateStatus(Long id) {
        User user = userRepository.findById(id);
        if (user == null) {
            throw new IllegalArgumentException("Korisnik sa ID-em " + id + " ne postoji");
        }
        // Samo content creator može da se deaktivira
        if (user.isAdmin()) {
            throw new IllegalArgumentException("Administrator ne može da se deaktivira");
        }

        User.Status newStatus = user.isActive() ? User.Status.INACTIVE : User.Status.ACTIVE;
        return new UserResponse(userRepository.updateStatus(id, newStatus));
    }

    public UserResponse login(LoginRequest request) {
        User user = userRepository.findByEmail(request.getEmail());
        if (user == null) {
            throw new IllegalArgumentException("Pogrešan email ili lozinka");
        }
        if (!user.getPasswordHash().equals(hashPassword(request.getPassword()))) {
            throw new IllegalArgumentException("Pogrešan email ili lozinka");
        }
        if (!user.isActive()) {
            throw new IllegalArgumentException("Vaš nalog je deaktiviran");
        }
        return new UserResponse(user);
    }

    public UserResponse findByEmail(String email) {
        User user = userRepository.findByEmail(email);
        if (user == null) {
            throw new IllegalArgumentException("Korisnik sa email adresom '" + email + "' ne postoji");
        }
        return new UserResponse(user);
    }

    public User findEntityByEmail(String email) {
        return userRepository.findByEmail(email);
    }

    public User findEntityById(Long id) {
        return userRepository.findById(id);
    }

    public static String hashPassword(String password) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hash = digest.digest(password.getBytes(StandardCharsets.UTF_8));
            StringBuilder hexString = new StringBuilder();
            for (byte b : hash) {
                String hex = Integer.toHexString(0xff & b);
                if (hex.length() == 1) hexString.append('0');
                hexString.append(hex);
            }
            return hexString.toString();
        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException("SHA-256 nije dostupan", e);
        }
    }
}