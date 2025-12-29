package com.shreyasnandurkar.TicketingSystem.controller;

import com.shreyasnandurkar.TicketingSystem.dto.TicketRequestDto;
import com.shreyasnandurkar.TicketingSystem.entity.Ticket;
import com.shreyasnandurkar.TicketingSystem.entity.TicketStatus;
import com.shreyasnandurkar.TicketingSystem.service.TicketService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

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

    @PutMapping("/{ticketId}/assign")
    public ResponseEntity<Ticket>assignTicket(@PathVariable UUID ticketId, @RequestParam String agentUsername){
        return ResponseEntity.ok(ticketService.assignTicket(ticketId, agentUsername));
    }

    @PutMapping("/{ticketId}/status")
    public ResponseEntity<Ticket>updateTicketStatus(@PathVariable UUID ticketId, @RequestParam TicketStatus newTicketStatus){
        return ResponseEntity.ok(ticketService.updateTicketStatus(ticketId, newTicketStatus));
    }

    @PutMapping("/{ticketId}/claim")
    public ResponseEntity<Ticket>claimTicket(@PathVariable UUID ticketId){
        return ResponseEntity.ok(ticketService.claimTicket(ticketId));
    }

    @GetMapping("/search")
    public ResponseEntity<List<Ticket>> searchTickets(
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String priority,
            @RequestParam(required = false) String keyword
    ) throws Exception {
        // Delegate purely to Service
        List<Ticket> results = ticketService.searchTickets(
                status,
                priority,
                keyword
        );

        return ResponseEntity.ok(results);
    }
}
