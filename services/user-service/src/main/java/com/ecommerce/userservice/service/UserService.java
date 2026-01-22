package com.ecommerce.userservice.service;

import com.ecommerce.userservice.dto.UserRequestDto;
import com.ecommerce.userservice.dto.UserResponseDto;
import com.ecommerce.userservice.dto.UserUpdateDto;
import com.ecommerce.userservice.entity.User;
import com.ecommerce.userservice.entity.UserStatus;
import com.ecommerce.userservice.exception.DuplicateEmailException;
import com.ecommerce.userservice.exception.UserNotFoundException;
import com.ecommerce.userservice.mapper.UserMapper;
import com.ecommerce.userservice.repository.UserRepository;
import com.ecommerce.userservice.validator.UserValidator;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class UserService {

    private static final Logger logger = LoggerFactory.getLogger(UserService.class);

    private final UserRepository userRepository;
    private final UserMapper userMapper;
    private final UserValidator userValidator;

    public UserService(UserRepository userRepository, UserMapper userMapper, UserValidator userValidator) {
        this.userRepository = userRepository;
        this.userMapper = userMapper;
        this.userValidator = userValidator;
    }

    @Transactional
    public UserResponseDto createUser(UserRequestDto requestDto) {
        logger.info("Creating user with email: {}", requestDto.getEmail());

        userValidator.validateUserCreation(requestDto);

        if (userRepository.existsByEmail(requestDto.getEmail())) {
            logger.error("Email already exists: {}", requestDto.getEmail());
            throw new DuplicateEmailException("Email already registered: " + requestDto.getEmail());
        }

        User user = userMapper.toEntity(requestDto);
        User savedUser = userRepository.save(user);

        logger.info("User created successfully with ID: {}", savedUser.getId());
        return userMapper.toResponseDto(savedUser);
    }

    @Transactional(readOnly = true)
    public UserResponseDto getUserById(Long id) {
        logger.info("Fetching user with ID: {}", id);

        User user = findUserByIdOrThrow(id);
        return userMapper.toResponseDto(user);
    }

    @Transactional(readOnly = true)
    public UserResponseDto getUserByEmail(String email) {
        logger.info("Fetching user with email: {}", email);

        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new UserNotFoundException("User not found with email: " + email));

        return userMapper.toResponseDto(user);
    }

    @Transactional(readOnly = true)
    public List<UserResponseDto> getAllUsers() {
        logger.info("Fetching all users");

        return userRepository.findAll()
                .stream()
                .map(userMapper::toResponseDto)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<UserResponseDto> getActiveUsers() {
        logger.info("Fetching active users");

        return userRepository.findByStatus(UserStatus.ACTIVE)
                .stream()
                .map(userMapper::toResponseDto)
                .collect(Collectors.toList());
    }

    @Transactional
    public UserResponseDto updateUser(Long id, UserUpdateDto updateDto) {
        logger.info("Updating user with ID: {}", id);

        User user = findUserByIdOrThrow(id);

        userValidator.validateUserUpdate(updateDto);

        updateUserFields(user, updateDto);

        User updatedUser = userRepository.save(user);

        logger.info("User updated successfully with ID: {}", updatedUser.getId());
        return userMapper.toResponseDto(updatedUser);
    }

    @Transactional
    public void deleteUser(Long id) {
        logger.info("Deleting user with ID: {}", id);

        User user = findUserByIdOrThrow(id);
        user.setStatus(UserStatus.DELETED);
        userRepository.save(user);

        logger.info("User marked as deleted with ID: {}", id);
    }

    @Transactional
    public void activateUser(Long id) {
        logger.info("Activating user with ID: {}", id);

        User user = findUserByIdOrThrow(id);
        user.setStatus(UserStatus.ACTIVE);
        userRepository.save(user);

        logger.info("User activated with ID: {}", id);
    }

    @Transactional
    public void suspendUser(Long id) {
        logger.info("Suspending user with ID: {}", id);

        User user = findUserByIdOrThrow(id);
        user.setStatus(UserStatus.SUSPENDED);
        userRepository.save(user);

        logger.info("User suspended with ID: {}", id);
    }

    private User findUserByIdOrThrow(Long id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new UserNotFoundException("User not found with ID: " + id));
    }

    private void updateUserFields(User user, UserUpdateDto updateDto) {
        if (updateDto.getFirstName() != null) {
            user.setFirstName(updateDto.getFirstName());
        }
        if (updateDto.getLastName() != null) {
            user.setLastName(updateDto.getLastName());
        }
        if (updateDto.getPhoneNumber() != null) {
            user.setPhoneNumber(updateDto.getPhoneNumber());
        }
        if (updateDto.getAddress() != null) {
            user.setAddress(updateDto.getAddress());
        }
    }
}
