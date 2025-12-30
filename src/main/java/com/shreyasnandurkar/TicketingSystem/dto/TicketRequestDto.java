package com.shreyasnandurkar.TicketingSystem.dto;

import com.shreyasnandurkar.TicketingSystem.entity.Priority;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class TicketRequestDto {
    private String title;
    private String description;
    private Priority priority;
}
