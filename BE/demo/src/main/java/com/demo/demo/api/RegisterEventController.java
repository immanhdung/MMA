package com.demo.demo.api;

import com.demo.demo.dto.PostImageRequestDto;
import com.demo.demo.dto.RegisterRequestDto;
import com.demo.demo.dto.RegisterResponseDto;
import com.demo.demo.service.RegisterEventService;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/register-event")
@SecurityRequirement(name = "api")
public class RegisterEventController {
    private final RegisterEventService registerService;

    @Autowired
    public RegisterEventController(RegisterEventService registerService) {
        this.registerService = registerService;
    }

    /**
     * API 1: Register an account for a specific event.
     * HTTP Method: POST
     * Endpoint: /api/registrations
     * Body: { "accountId": 1, "eventId": 1 }
     *
     * @param requestDto DTO containing the accountId and eventId.
     * @return A ResponseEntity containing the created registration details and HTTP status 201 (Created).
     */
    @PostMapping
    public ResponseEntity<RegisterResponseDto> registerForEvent(@RequestBody RegisterRequestDto requestDto) {
        RegisterResponseDto createdRegister = registerService.registerForEvent(requestDto);
        return new ResponseEntity<>(createdRegister, HttpStatus.CREATED);
    }

    /**
     * API 2: Perform check-in for a specific registration.
     * HTTP Method: PATCH
     * Endpoint: /api/registrations/{id}/check-in
     *
     * @param id The ID of the registration record.
     * @return A ResponseEntity containing the updated registration details (with checkInTime populated) and HTTP status 200 (OK).
     */
    @PatchMapping("/{id}/check-in")
    public ResponseEntity<RegisterResponseDto> checkIn(@PathVariable("id") Long id) {
        RegisterResponseDto checkedInRegister = registerService.checkIn(id);
        return ResponseEntity.ok(checkedInRegister);
    }

    /**
     * API 3: Add one or more images to a specific registration.
     * HTTP Method: PATCH
     * Endpoint: /api/registrations/{id}/images
     * Body: { "imageUrls": ["http://example.com/image1.jpg", "http://example.com/image2.png"] }
     *
     * @param id The ID of the registration record.
     * @param requestDto DTO containing a list of image URLs.
     * @return A ResponseEntity containing the updated registration details (with new images) and HTTP status 200 (OK).
     */
    @PatchMapping("/{id}/images")
    public ResponseEntity<RegisterResponseDto> postImages(
            @PathVariable("id") Long id,
            @RequestBody PostImageRequestDto requestDto) {
        RegisterResponseDto updatedRegister = registerService.addImages(id, requestDto);
        return ResponseEntity.ok(updatedRegister);
    }
}
