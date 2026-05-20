package com.bcone.copilot.web.service;

import com.bcone.copilot.web.model.Ticket;
import com.bcone.copilot.web.repository.TicketRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.scheduling.annotation.Scheduled;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.security.SecureRandom;
import java.util.List;
import java.util.Optional;

@Service
public class TicketService {

    private final TicketRepository repo;
    private final SecureRandom random = new SecureRandom();
    private static final int MAX_SEATS = 100;
    private final Logger log = LoggerFactory.getLogger(getClass());

    public TicketService(TicketRepository repo) {
        this.repo = repo;
    }

    public List<Ticket> listAll() {
        return repo.findAll();
    }

    public Optional<Ticket> findById(String ticketId) {
        return repo.findById(ticketId);
    }

    @Transactional
    public Ticket createTicket(String name, Integer age, Integer seat) {
        // Check limits
        if (repo.count() >= MAX_SEATS) {
            throw new IllegalStateException("Sorry. All seats are currently booked!");
        }
        if (seat < 1 || seat > MAX_SEATS) {
            throw new IllegalArgumentException("Seat must be between 1 and " + MAX_SEATS);
        }
        if (repo.findBySeat(seat).isPresent()) {
            throw new IllegalStateException("Seat already booked");
        }

        String id = generateUniqueTicketId();
        Ticket t = new Ticket(id, name, age, seat);
        return repo.save(t);
    }

    @Transactional
    public Ticket updateTicket(String ticketId, String name, Integer age) {
        Ticket t = repo.findById(ticketId).orElseThrow(() -> new IllegalArgumentException("Ticket not found"));
        t.setName(name);
        t.setAge(age);
        return repo.save(t);
    }

    @Transactional
    public void deleteTicket(String ticketId) {
        if (!repo.existsById(ticketId)) throw new IllegalArgumentException("Ticket not found");
        repo.deleteById(ticketId);
    }

    private String generateUniqueTicketId() {
        // generate 6-digit numeric id
        for (int i = 0; i < 10_000; i++) {
            int num = 100000 + random.nextInt(900000);
            String id = Integer.toString(num);
            if (!repo.existsById(id)) return id;
        }
        throw new IllegalStateException("Unable to generate unique ticket id");
    }

    /**
     * Scheduler that automatically books all currently available seats.
     * Runs shortly after startup and then every 60 seconds.
     * It will create tickets for any seat numbers (1..MAX_SEATS) that are not booked yet.
     */
   /* @Scheduled(initialDelayString = "5000", fixedDelayString = "60000")
    @Transactional
    public void autoBookAvailableSeats() {
        long current = repo.count();
        if (current >= MAX_SEATS) {
            log.info("No auto-booking: all seats already booked ({}).", current);
            return;
        }

        log.info("Auto-booking started. Currently booked: {}. Will attempt to fill remaining seats up to {}.", current, MAX_SEATS);

        for (int seat = 1; seat <= MAX_SEATS; seat++) {
            if (repo.findBySeat(seat).isPresent()) continue;

            try {
                String name = "Auto-" + seat;
                int age = 18 + random.nextInt(43); // 18..60
                // create and save ticket directly inside transaction
                String id = generateUniqueTicketId();
                Ticket t = new Ticket(id, name, age, seat);
                repo.save(t);
                log.info("Auto-booked seat {} with id {}.", seat, id);
            } catch (Exception e) {
                log.warn("Failed to auto-book seat {}: {}", seat, e.getMessage());
            }

            if (repo.count() >= MAX_SEATS) {
                log.info("Auto-booking complete: all seats booked.");
                break;
            }
        }
    }*/
}
