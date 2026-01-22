package com.ecommerce.userservice.validator;

import com.ecommerce.userservice.dto.UserRequestDto;
import com.ecommerce.userservice.dto.UserUpdateDto;
import com.ecommerce.userservice.exception.InvalidUserDataException;
import org.springframework.stereotype.Component;

@Component
public class UserValidator {

    private static final int MIN_PASSWORD_LENGTH = 8;
    private static final int MIN_NAME_LENGTH = 2;
    private static final int MAX_NAME_LENGTH = 50;

    public void validateUserCreation(UserRequestDto requestDto) {
        validateEmail(requestDto.getEmail());
        validatePassword(requestDto.getPassword());
        validateName(requestDto.getFirstName(), "First name");
        validateName(requestDto.getLastName(), "Last name");
        validatePhoneNumber(requestDto.getPhoneNumber());
        validateAddress(requestDto.getAddress());
    }

    public void validateUserUpdate(UserUpdateDto updateDto) {
        if (updateDto.getFirstName() != null) {
            validateName(updateDto.getFirstName(), "First name");
        }
        if (updateDto.getLastName() != null) {
            validateName(updateDto.getLastName(), "Last name");
        }
        if (updateDto.getPhoneNumber() != null) {
            validatePhoneNumber(updateDto.getPhoneNumber());
        }
        if (updateDto.getAddress() != null) {
            validateAddress(updateDto.getAddress());
        }
    }

    private void validateEmail(String email) {
        if (email == null || email.trim().isEmpty()) {
            throw new InvalidUserDataException("Email cannot be empty");
        }
        if (!email.matches("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$")) {
            throw new InvalidUserDataException("Invalid email format");
        }
    }

    private void validatePassword(String password) {
        if (password == null || password.length() < MIN_PASSWORD_LENGTH) {
            throw new InvalidUserDataException("Password must be at least " + MIN_PASSWORD_LENGTH + " characters");
        }
        if (!password.matches(".*[A-Z].*")) {
            throw new InvalidUserDataException("Password must contain at least one uppercase letter");
        }
        if (!password.matches(".*[a-z].*")) {
            throw new InvalidUserDataException("Password must contain at least one lowercase letter");
        }
        if (!password.matches(".*[0-9].*")) {
            throw new InvalidUserDataException("Password must contain at least one digit");
        }
    }

    private void validateName(String name, String fieldName) {
        if (name == null || name.trim().isEmpty()) {
            throw new InvalidUserDataException(fieldName + " cannot be empty");
        }
        if (name.length() < MIN_NAME_LENGTH || name.length() > MAX_NAME_LENGTH) {
            throw new InvalidUserDataException(fieldName + " must be between " + MIN_NAME_LENGTH + " and " + MAX_NAME_LENGTH + " characters");
        }
    }

    private void validatePhoneNumber(String phoneNumber) {
        if (phoneNumber == null || !phoneNumber.matches("^[0-9]{10,15}$")) {
            throw new InvalidUserDataException("Phone number must be between 10 and 15 digits");
        }
    }

    private void validateAddress(String address) {
        if (address == null || address.trim().isEmpty()) {
            throw new InvalidUserDataException("Address cannot be empty");
        }
        if (address.length() < 10) {
            throw new InvalidUserDataException("Address must be at least 10 characters");
        }
    }
}
