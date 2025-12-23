package com.shreyasnandurkar.TicketingSystem.controller;

import com.shreyasnandurkar.TicketingSystem.dto.TicketRequestDto;
import com.shreyasnandurkar.TicketingSystem.entity.Ticket;
import com.shreyasnandurkar.TicketingSystem.service.TicketService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/tickets")
public class TicketController {

    private final TicketService ticketService;

    public TicketController(TicketService ticketService) {
        this.ticketService = ticketService;
    }

    @PostMapping
    public ResponseEntity<Ticket>createTicket(@RequestBody TicketRequestDto dto){
        return ResponseEntity.ok(ticketService.createTicket(dto));
    }

    @GetMapping
    public ResponseEntity<List<Ticket>>getAllTickets() throws Exception {
        return ResponseEntity.ok(ticketService.getAllTickets());
    }
}
