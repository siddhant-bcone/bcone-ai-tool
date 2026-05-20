package com.bcone.copilot.web.model;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.Id;
import javax.persistence.Table;
import javax.validation.constraints.Max;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Size;

@Entity
@Table(name = "tickets")
public class Ticket {

    @Id
    @Column(name = "ticket_id", length = 6)
    private String ticketId; // 6-digit id as string

    @NotBlank
    @Size(max = 50)
    private String name;

    @NotNull
    @Max(125)
    private Integer age;

    @NotNull
    @Column(unique = true)
    private Integer seat; // 1..100

    public Ticket() {}

    public Ticket(String ticketId, String name, Integer age, Integer seat) {
        this.ticketId = ticketId;
        this.name = name;
        this.age = age;
        this.seat = seat;
    }

    public String getTicketId() {
        return ticketId;
    }

    public void setTicketId(String ticketId) {
        this.ticketId = ticketId;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public Integer getAge() {
        return age;
    }

    public void setAge(Integer age) {
        this.age = age;
    }

    public Integer getSeat() {
        return seat;
    }

    public void setSeat(Integer seat) {
        this.seat = seat;
    }
}
