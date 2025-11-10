package com.demo.demo.dto;

import com.demo.demo.enums.EventStatus;
import lombok.Data;

import java.util.Date;

@Data // Includes @Getter, @Setter, @ToString, @EqualsAndHashCode
public class EventDto {
    private long id;
    private String name;
    private String description;
    private String location;
    private EventStatus status;
    private Date startTime;
    long categoryId;
}
