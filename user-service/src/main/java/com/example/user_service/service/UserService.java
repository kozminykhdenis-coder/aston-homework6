package com.example.user_service.service;

import com.example.user_service.dto.UserRequest;
import com.example.user_service.dto.UserResponse;
import com.example.user_service.entity.User;
import com.example.user_service.model.UserEvent;
import com.example.user_service.repository.UserRepository;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@Slf4j
public class UserService {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private KafkaProducerService kafkaProducerService;

    @Transactional
    @CircuitBreaker(name = "userService", fallbackMethod = "createUserFallback")
    public UserResponse createUser(UserRequest userRequest) {
        log.info("Creating new user: {}", userRequest.getEmail());

        User user = User.builder()
                .name(userRequest.getName())
                .email(userRequest.getEmail())
                .age(userRequest.getAge())
                .createdAt(LocalDateTime.now())
                .build();

        User savedUser = userRepository.save(user);

        UserEvent event = new UserEvent("CREATED", savedUser.getEmail());
        kafkaProducerService.sendUserEvent(event);

        log.info("User created successfully: {}", savedUser.getId());
        return mapToResponse(savedUser);
    }

    private UserResponse createUserFallback(UserRequest userRequest, Throwable t) {
        log.error("Fallback for createUser, error: {}", t.getMessage());
        throw new RuntimeException("User service is temporarily unavailable");
    }

    @CircuitBreaker(name = "userService", fallbackMethod = "getUserByIdFallback")
    public Optional<UserResponse> getUserById(Long id) {
        log.info("Fetching user with id: {}", id);
        return userRepository.findById(id)
                .map(this::mapToResponse);
    }

    private Optional<UserResponse> getUserByIdFallback(Long id, Throwable t) {
        log.error("Fallback for getUserById, error: {}", t.getMessage());
        return Optional.empty();
    }

    @CircuitBreaker(name = "userService", fallbackMethod = "getAllUsersFallback")
    public List<UserResponse> getAllUsers() {
        log.info("Fetching all users");
        return userRepository.findAll().stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    private List<UserResponse> getAllUsersFallback(Throwable t) {
        log.error("Fallback for getAllUsers, error: {}", t.getMessage());
        throw new RuntimeException("Unable to fetch users at the moment");
    }

    @Transactional
    @CircuitBreaker(name = "userService", fallbackMethod = "updateUserFallback")
    public UserResponse updateUser(Long id, UserRequest userRequest) {
        log.info("Updating user with id: {}", id);

        User user = userRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("User not found with id: " + id));

        user.setName(userRequest.getName());
        user.setEmail(userRequest.getEmail());
        user.setAge(userRequest.getAge());

        User updatedUser = userRepository.save(user);
        log.info("User updated successfully: {}", id);

        return mapToResponse(updatedUser);
    }

    private UserResponse updateUserFallback(Long id, UserRequest userRequest, Throwable t) {
        log.error("Fallback for updateUser, error: {}", t.getMessage());
        throw new RuntimeException("Unable to update user at the moment");
    }

    @Transactional
    @CircuitBreaker(name = "userService", fallbackMethod = "deleteUserFallback")
    public void deleteUser(Long id) {
        log.info("Deleting user with id: {}", id);

        User user = userRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("User not found with id: " + id));

        userRepository.deleteById(id);

        UserEvent event = new UserEvent("DELETED", user.getEmail());
        kafkaProducerService.sendUserEvent(event);

        log.info("User deleted successfully: {}", id);
    }

    private void deleteUserFallback(Long id, Throwable t) {
        log.error("Fallback for deleteUser, error: {}", t.getMessage());
        throw new RuntimeException("Unable to delete user at the moment");
    }

    private UserResponse mapToResponse(User user) {
        return UserResponse.builder()
                .id(user.getId())
                .name(user.getName())
                .email(user.getEmail())
                .age(user.getAge())
                .createdAt(user.getCreatedAt())
                .build();
    }
}
