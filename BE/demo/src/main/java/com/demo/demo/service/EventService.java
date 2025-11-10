package com.demo.demo.service;

import com.demo.demo.dto.EventDto;
import com.demo.demo.entity.Category;
import com.demo.demo.entity.Event;
import com.demo.demo.enums.EventStatus;
import com.demo.demo.exception.exceptions.BadRequestException;
import com.demo.demo.repository.CategoryRepository;
import com.demo.demo.repository.EventRepository;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class EventService {
    private final EventRepository eventRepository;
    private final CategoryRepository categoryRepository; // Dependency for Category

    @Autowired
    public EventService(EventRepository eventRepository, CategoryRepository categoryRepository) {
        this.eventRepository = eventRepository;
        this.categoryRepository = categoryRepository;
    }

    // CREATE
    @Transactional
    public EventDto createEvent(EventDto eventDto) {
        // Find the category entity using the provided categoryId
        Category category = categoryRepository.findById(eventDto.getCategoryId())
                .orElseThrow(() -> new BadRequestException("Category not found with id: " + eventDto.getCategoryId()));

        Event event = toEntity(eventDto);
        event.setCategory(category); // Associate the category with the event

        // Set a default status for new events
        event.setStatus(EventStatus.UPCOMING);
        Event savedEvent = eventRepository.save(event);
        return toDto(savedEvent);
    }

    public List<EventDto> getAllActiveEvents() {
        return eventRepository.findAllByStatusNot(EventStatus.CANCELLED)
                .stream()
                .map(this::toDto)
                .collect(Collectors.toList());
    }

    public EventDto getEventById(Long id) {
        Event event = eventRepository.findByIdAndStatusNot(id, EventStatus.CANCELLED)
                .orElseThrow(() -> new BadRequestException("Event not found with id: " + id));
        return toDto(event);
    }

    // UPDATE
    @Transactional
    public EventDto updateEvent(Long id, EventDto eventDetails) {
        Event event = eventRepository.findByIdAndStatusNot(id, EventStatus.CANCELLED)
                .orElseThrow(() -> new BadRequestException("Event not found with id: " + id));

        event.setName(eventDetails.getName());
        event.setDescription(eventDetails.getDescription());
        event.setLocation(eventDetails.getLocation());
        event.setStartTime(eventDetails.getStartTime());

        if (eventDetails.getStatus() != null) {
            event.setStatus(eventDetails.getStatus());
        }

        // Check if the category needs to be updated
        if (eventDetails.getCategoryId() != 0 && (event.getCategory() == null || event.getCategory().getId() != eventDetails.getCategoryId())) {
            Category category = categoryRepository.findById(eventDetails.getCategoryId())
                    .orElseThrow(() -> new BadRequestException("Category not found with id: " + eventDetails.getCategoryId()));
            event.setCategory(category);
        }

        Event updatedEvent = eventRepository.save(event);
        return toDto(updatedEvent);
    }

    // DELETE (Logical)
    @Transactional
    public void deleteEvent(Long id) {
        Event event = eventRepository.findByIdAndStatusNot(id, EventStatus.CANCELLED)
                .orElseThrow(() -> new BadRequestException("Event not found with id: " + id));

        // This is the logical delete: we just change the status.
        event.setStatus(EventStatus.CANCELLED);
        eventRepository.save(event);
    }

    // --- Helper methods for DTO/Entity conversion ---
    private EventDto toDto(Event event) {
        EventDto dto = new EventDto();
        dto.setId(event.getId());
        dto.setName(event.getName());
        dto.setDescription(event.getDescription());
        dto.setLocation(event.getLocation());
        dto.setStatus(event.getStatus());
        dto.setStartTime(event.getStartTime());
        // Map the category ID from the entity to the DTO
        if (event.getCategory() != null) {
            dto.setCategoryId(event.getCategory().getId());
        }
        return dto;
    }

    private Event toEntity(EventDto dto) {
        Event event = new Event();
        // ID and Category are set in the main service methods, not here.
        event.setName(dto.getName());
        event.setDescription(dto.getDescription());
        event.setLocation(dto.getLocation());
        event.setStatus(dto.getStatus());
        event.setStartTime(dto.getStartTime());
        return event;
    }
}