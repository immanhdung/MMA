package com.demo.demo.service;

import com.demo.demo.dto.PostImageRequestDto;
import com.demo.demo.dto.RegisterRequestDto;
import com.demo.demo.dto.RegisterResponseDto;
import com.demo.demo.entity.Account;
import com.demo.demo.entity.Event;
import com.demo.demo.entity.Register;
import com.demo.demo.enums.EventStatus;
import com.demo.demo.exception.exceptions.BadRequestException;
import com.demo.demo.repository.AuthenticationRepository;
import com.demo.demo.repository.EventRepository;
import com.demo.demo.repository.RegisterRepository;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;

@Service
public class RegisterEventService {
    private final RegisterRepository registerRepository;
    private final AuthenticationRepository accountRepository; // Assuming you have this
    private final EventRepository eventRepository;     // Assuming you have this

    @Autowired
    public RegisterEventService(RegisterRepository registerRepository, AuthenticationRepository accountRepository, EventRepository eventRepository) {
        this.registerRepository = registerRepository;
        this.accountRepository = accountRepository;
        this.eventRepository = eventRepository;
    }

    /**
     * API 1: Registers an account for an event.
     */
    @Transactional
    public RegisterResponseDto registerForEvent(RegisterRequestDto requestDto) {
        // 1. Check for duplicate registration
        if (registerRepository.existsByAccountIdAndEventId(requestDto.getAccountId(), requestDto.getEventId())) {
            throw new BadRequestException("Account is already registered for this event.");
        }

        // 2. Fetch related entities
        Account account = accountRepository.findById(requestDto.getAccountId())
                .orElseThrow(() -> new BadRequestException("Account not found with id: " + requestDto.getAccountId()));

        Event event = eventRepository.findById(requestDto.getEventId())
                .orElseThrow(() -> new BadRequestException("Event not found with id: " + requestDto.getEventId()));

        // 3. Business logic validation
        if (event.getStatus() == EventStatus.CANCELLED || event.getStatus() == EventStatus.COMPLETED) {
            throw new BadRequestException("Cannot register for an event that is cancelled or completed.");
        }

        // 4. Create and save the new registration
        Register newRegister = new Register();
        newRegister.setAccount(account);
        newRegister.setEvent(event);
        // checkInTime and images are null/empty by default

        Register savedRegister = registerRepository.save(newRegister);

        return toDto(savedRegister);
    }

    /**
     * API 2: Checks in a user for an event they are registered for.
     */
    @Transactional
    public RegisterResponseDto checkIn(Long registerId) {
        // 1. Find the registration
        Register register = registerRepository.findById(registerId)
                .orElseThrow(() -> new BadRequestException("Registration not found with id: " + registerId));

        // 2. Business logic validation
        if (register.getCheckInTime() != null) {
            throw new BadRequestException("User has already checked in.");
        }

        // 3. Update and save
        register.setCheckInTime(new Date());
        Register updatedRegister = registerRepository.save(register);

        return toDto(updatedRegister);
    }

    /**
     * API 3: Posts one or more images for a registration.
     */
    @Transactional
    public RegisterResponseDto addImages(Long registerId, PostImageRequestDto requestDto) {
        // 1. Find the registration
        Register register = registerRepository.findById(registerId)
                .orElseThrow(() -> new BadRequestException("Registration not found with id: " + registerId));

        // 2. Business logic validation (optional: require check-in before posting images)
        if (register.getCheckInTime() == null) {
            throw new BadRequestException("Must check in before posting images.");
        }
        if (requestDto.getImageUrls() == null || requestDto.getImageUrls().isEmpty()) {
            throw new BadRequestException("Image URL list cannot be empty.");
        }

        // 3. Update the image list and save
        List<String> images = register.getImages();
        images.addAll(requestDto.getImageUrls());

        Register updatedRegister = registerRepository.save(register);

        return toDto(updatedRegister);
    }


    // --- Helper method for DTO conversion ---
    private RegisterResponseDto toDto(Register register) {
        RegisterResponseDto dto = new RegisterResponseDto();
        dto.setId(register.getId());
        dto.setCheckInTime(register.getCheckInTime());
        dto.setImages(register.getImages());
        // Map parent IDs to avoid sending full objects
        if (register.getAccount() != null) {
            dto.setAccountId(register.getAccount().getId());
        }
        if (register.getEvent() != null) {
            dto.setEventId(register.getEvent().getId());
        }
        return dto;
    }
}
