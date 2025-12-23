package com.shreyasnandurkar.TicketingSystem.dto;

import com.shreyasnandurkar.TicketingSystem.entity.Priority;
import lombok.Data;

@Data
public class TicketRequestDto {
    private String title;
    private String description;
    private Priority priority;
}
