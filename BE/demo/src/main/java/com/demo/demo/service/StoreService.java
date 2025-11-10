package com.demo.demo.service;

import com.demo.demo.dto.StoreDto;
import com.demo.demo.entity.Event;
import com.demo.demo.entity.Store;
import com.demo.demo.exception.exceptions.BadRequestException;
import com.demo.demo.repository.EventRepository;
import com.demo.demo.repository.StoreRepository;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class StoreService {
    private final StoreRepository storeRepository;
    private final EventRepository eventRepository; // Needed to link stores to events

    @Autowired
    public StoreService(StoreRepository storeRepository, EventRepository eventRepository) {
        this.storeRepository = storeRepository;
        this.eventRepository = eventRepository;
    }

    // --- CREATE ---
    @Transactional
    public StoreDto createStore(StoreDto storeDto) {
        Event event = eventRepository.findById(storeDto.getEventId())
                .orElseThrow(() -> new BadRequestException("Event not found with id: " + storeDto.getEventId()));

        Store store = new Store();
        store.setName(storeDto.getName());
        store.setDescription(storeDto.getDescription());
        store.setEvent(event); // Associate with the found event

        Store savedStore = storeRepository.save(store);
        return toDto(savedStore);
    }

    // --- READ ---
    public StoreDto getStoreById(Long storeId) {
        Store store = storeRepository.findById(storeId)
                .orElseThrow(() -> new BadRequestException("Store not found with id: " + storeId));
        return toDto(store);
    }

    public List<StoreDto> getStoresByEventId(Long eventId) {
        if (!eventRepository.existsById(eventId)) {
            throw new BadRequestException("Event not found with id: " + eventId);
        }
        return storeRepository.findAllByEventId(eventId)
                .stream()
                .map(this::toDto)
                .collect(Collectors.toList());
    }

    // --- UPDATE ---
    @Transactional
    public StoreDto updateStore(Long storeId, StoreDto storeDetails) {
        Store store = storeRepository.findById(storeId)
                .orElseThrow(() -> new BadRequestException("Store not found with id: " + storeId));

        store.setName(storeDetails.getName());
        store.setDescription(storeDetails.getDescription());

        // If the event ID is being changed, validate and update the association
        if (store.getEvent().getId() != storeDetails.getEventId()) {
            Event newEvent = eventRepository.findById(storeDetails.getEventId())
                    .orElseThrow(() -> new BadRequestException("New event not found with id: " + storeDetails.getEventId()));
            store.setEvent(newEvent);
        }

        Store updatedStore = storeRepository.save(store);
        return toDto(updatedStore);
    }

    // --- DELETE ---
    @Transactional
    public void deleteStore(Long storeId) {
        if (!storeRepository.existsById(storeId)) {
            throw new BadRequestException("Store not found with id: " + storeId);
        }
        storeRepository.deleteById(storeId);
    }

    // --- Helper DTO Mapper ---
    private StoreDto toDto(Store store) {
        StoreDto dto = new StoreDto();
        dto.setId(store.getId());
        dto.setName(store.getName());
        dto.setDescription(store.getDescription());
        if (store.getEvent() != null) {
            dto.setEventId(store.getEvent().getId());
        }
        return dto;
    }
}
