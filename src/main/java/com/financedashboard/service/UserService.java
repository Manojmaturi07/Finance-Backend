package com.financedashboard.service;

import com.financedashboard.dto.CreateUserRequestDto;
import com.financedashboard.dto.UpdateUserRequestDto;
import com.financedashboard.dto.UserResponseDto;
import com.financedashboard.exception.DuplicateResourceException;
import com.financedashboard.exception.ResourceNotFoundException;
import com.financedashboard.model.User;
import com.financedashboard.repository.UserRepository;
import java.util.List;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Slf4j
public class UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Transactional(readOnly = true)
    public List<UserResponseDto> findAll() {
        return userRepository.findAll().stream().map(this::toDto).collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public UserResponseDto findById(Long id) {
        return userRepository.findById(id).map(this::toDto).orElseThrow(() -> notFound(id));
    }

    @Transactional
    public UserResponseDto create(CreateUserRequestDto request) {
        if (userRepository.existsByEmail(request.getEmail())) {
            log.warn("User create rejected: duplicate email={}", request.getEmail());
            throw new DuplicateResourceException("Email already registered: " + request.getEmail());
        }
        User user =
                User.builder()
                        .name(request.getName())
                        .email(request.getEmail().trim().toLowerCase())
                        .password(passwordEncoder.encode(request.getPassword()))
                        .role(request.getRole())
                        .isActive(request.isActive())
                        .build();
        User saved = userRepository.save(user);
        log.info("User created id={} role={}", saved.getId(), saved.getRole());
        return toDto(saved);
    }

    @Transactional
    public UserResponseDto update(Long id, UpdateUserRequestDto request) {
        User user = userRepository.findById(id).orElseThrow(() -> notFound(id));
        if (request.getName() != null) {
            user.setName(request.getName());
        }
        if (request.getEmail() != null) {
            String email = request.getEmail().trim().toLowerCase();
            if (userRepository.existsByEmailAndIdNot(email, id)) {
                log.warn("User update rejected: email in use email={} id={}", email, id);
                throw new DuplicateResourceException("Email already in use: " + email);
            }
            user.setEmail(email);
        }
        if (request.getPassword() != null && !request.getPassword().isBlank()) {
            user.setPassword(passwordEncoder.encode(request.getPassword()));
        }
        if (request.getRole() != null) {
            user.setRole(request.getRole());
        }
        if (request.getActive() != null) {
            user.setActive(request.getActive());
        }
        User saved = userRepository.save(user);
        log.info("User updated id={}", saved.getId());
        return toDto(saved);
    }

    private ResourceNotFoundException notFound(Long id) {
        return new ResourceNotFoundException("User not found with id: " + id);
    }

    @Transactional
    public void delete(Long id) {
        if (!userRepository.existsById(id)) {
            throw notFound(id);
        }
        userRepository.deleteById(id);
        log.info("User hard-deleted id={}", id);
    }

    private UserResponseDto toDto(User user) {
        return UserResponseDto.builder()
                .id(user.getId())
                .name(user.getName())
                .email(user.getEmail())
                .role(user.getRole())
                .isActive(user.isActive())
                .build();
    }
}
