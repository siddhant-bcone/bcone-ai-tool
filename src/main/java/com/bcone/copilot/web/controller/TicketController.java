package com.bcone.copilot.web.controller;

import com.bcone.copilot.web.model.Ticket;
import com.bcone.copilot.web.service.TicketService;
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
    @GetMapping({"/", "/home"})
    public String home() {
        // forward to the main index page placed in static
        return "forward:/index.html";
    }

    @GetMapping("/booktickets")
    public String bookTicketsPage() {
        return "forward:/booktickets.html";
    }

    @GetMapping("/updateticket")
    public String updateTicketPage() {
        return "forward:/updateticket.html";
    }

    @GetMapping("/bookedtickets")
    public String bookedTicketsPage() {
        return "forward:/bookedtickets.html";
    }

    @GetMapping("/deletetickets")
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

        @GetMapping("/bookedtickets")
        public List<Ticket> list() {
            return service.listAll();
        }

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
        public ResponseEntity<?> update(@PathVariable String ticketId, @RequestBody TicketUpdateRequest req) {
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
