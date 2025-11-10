package com.demo.demo.dto;

import lombok.Data;

@Data
public class StoreDto {
    private long id;
    private String name;
    private String description;
    private long eventId; // To link the store to an event
}
