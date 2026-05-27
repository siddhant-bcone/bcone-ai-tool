package com.bcone.copilot.web.controller;

import com.bcone.copilot.web.model.Ticket;
import com.bcone.copilot.web.service.TicketService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Controller
public class TicketController {

    private final TicketService service;

    public TicketController(TicketService service) {
        this.service = service;
    }

    // Serve pages
    @GetMapping({"/", "/home", "/api", "/api/home"})
    public String home() {
        // forward to the main index page placed in static
        return "forward:/index.html";
    }
    @GetMapping({"/booktickets", "/api/booktickets"})
    public String bookTicketsPage() {
        return "forward:/booktickets.html";
    }

    @GetMapping({"/updateticket", "/api/updateticket"})
    public String updateTicketPage() {
        return "forward:/updateticket.html";
    }

    @GetMapping({"/bookedtickets", "/api/bookedtickets"})
    public String bookedTicketsPage() {
        return "forward:/bookedtickets.html";
    }

    @GetMapping({"/deletetickets", "/api/deletetickets"})
    public String deleteTicketsPage() {
        return "forward:/deletetickets.html";
    }

    // API endpoints
    @RestController
    @RequestMapping("/api")
    static class Api {

        private final TicketService service;

        public Api(TicketService service) {
            this.service = service;
        }

        // NOTE: /api/bookedtickets is intentionally not exposed as a public API.
        // The listAll() operation is considered internal-only. If server-side
        // components need the data they should call TicketService.listAll()
        // directly. Removing the mapping prevents clients from calling this endpoint.

        @PostMapping("/booktickets")
        public ResponseEntity<?> create(@RequestBody TicketCreateRequest req) {
            try {
                Ticket t = service.createTicket(req.name, req.age, req.seat);
                return ResponseEntity.ok(t);
            } catch (IllegalStateException | IllegalArgumentException e) {
                return ResponseEntity.badRequest().body(e.getMessage());
            }
        }

        @PutMapping("/updateticket/{ticketId}")
        public ResponseEntity<?> update(@PathVariable String ticketId,
                                        @RequestBody TicketUpdateRequest req) {
            // Access control for this endpoint is enforced by Spring Security (ROLE_ADMIN).
            try {
                Ticket t = service.updateTicket(ticketId, req.name, req.age);
                return ResponseEntity.ok(t);
            } catch (IllegalArgumentException e) {
                return ResponseEntity.badRequest().body(e.getMessage());
            }
        }

        @DeleteMapping("/deletetickets/{ticketId}")
        public ResponseEntity<?> delete(@PathVariable String ticketId) {
            try {
                service.deleteTicket(ticketId);
                return ResponseEntity.ok("Deleted");
            } catch (IllegalArgumentException e) {
                return ResponseEntity.badRequest().body(e.getMessage());
            }
        }
    }

    // DTOs
    static class TicketCreateRequest {
        public String name;
        public Integer age;
        public Integer seat;
    }

    static class TicketUpdateRequest {
        public String name;
        public Integer age;
    }
}
