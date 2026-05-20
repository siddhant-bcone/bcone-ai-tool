package com.bcone.copilot.web;

import com.bcone.copilot.web.model.Ticket;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;

import java.util.HashMap;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT,
        properties = {"spring.scheduling.enabled=false"})
public class AppTest {

    @LocalServerPort
    private int port;

    @Autowired
    private TestRestTemplate restTemplate;

    private String url(String path) {
        return "http://localhost:" + port + path;
    }

    @Test
    public void apiListInitiallyEmpty() {
        Ticket[] tickets = restTemplate.getForObject(url("/api/bookedtickets"), Ticket[].class);
        assertThat(tickets).isNotNull();
        assertThat(tickets).isEmpty();
    }

    @Test
    public void createUpdateDeleteFlow() {
        // Create
        Map<String, Object> createReq = new HashMap<>();
        createReq.put("name", "Alice");
        createReq.put("age", 30);
        createReq.put("seat", 1);

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        HttpEntity<Map<String, Object>> createEntity = new HttpEntity<>(createReq, headers);

        ResponseEntity<Ticket> createResp = restTemplate.postForEntity(url("/api/booktickets"), createEntity, Ticket.class);
        assertThat(createResp.getStatusCode().is2xxSuccessful()).isTrue();
        Ticket created = createResp.getBody();
        assertThat(created).isNotNull();
        assertThat(created.getName()).isEqualTo("Alice");
        assertThat(created.getAge()).isEqualTo(30);
        assertThat(created.getSeat()).isEqualTo(1);
        assertThat(created.getTicketId()).isNotNull();

        String id = created.getTicketId();

        // List should contain one
        Ticket[] tickets = restTemplate.getForObject(url("/api/bookedtickets"), Ticket[].class);
        assertThat(tickets).hasSize(1);

        // Update
        Map<String, Object> updateReq = new HashMap<>();
        updateReq.put("name", "AliceUpdated");
        updateReq.put("age", 31);
        HttpEntity<Map<String, Object>> updateEntity = new HttpEntity<>(updateReq, headers);

        ResponseEntity<Ticket> updateResp = restTemplate.exchange(url("/api/updateticket/" + id), HttpMethod.PUT, updateEntity, Ticket.class);
        assertThat(updateResp.getStatusCode().is2xxSuccessful()).isTrue();
        Ticket updated = updateResp.getBody();
        assertThat(updated).isNotNull();
        assertThat(updated.getName()).isEqualTo("AliceUpdated");
        assertThat(updated.getAge()).isEqualTo(31);

        // Delete
        ResponseEntity<String> deleteResp = restTemplate.exchange(url("/api/deletetickets/" + id), HttpMethod.DELETE, null, String.class);
        assertThat(deleteResp.getStatusCode().is2xxSuccessful()).isTrue();

        // List should be empty again
        Ticket[] after = restTemplate.getForObject(url("/api/bookedtickets"), Ticket[].class);
        assertThat(after).isEmpty();
    }
}
