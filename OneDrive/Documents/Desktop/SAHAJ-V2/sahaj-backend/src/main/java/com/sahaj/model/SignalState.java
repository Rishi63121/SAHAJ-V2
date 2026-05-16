package com.sahaj.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;

@Entity
@Table(name = "signal_state")
public class SignalState {

    @Id
    @Column(name = "junction_id", length = 3)
    private String junctionId;

    @Column(name = "mode", length = 20)
    private String mode; // STANDARD, DISPERSAL, SOURCE_HOLD

    @Column(name = "active_phase", length = 20)
    private String activePhase; // NORTH_SOUTH, EAST_WEST (Used in STANDARD mode)

    @Column(name = "outbound_green")
    private String outboundGreen; // Comma separated: "NORTH,EAST"

    @Column(name = "inbound_red")
    private String inboundRed; // Comma separated: "SOUTH,WEST"

    @Column(name = "timer_remaining")
    private Integer timerRemaining;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    public SignalState() {}

    public SignalState(String junctionId) {
        this.junctionId = junctionId;
        this.mode = "STANDARD";
        this.activePhase = "NORTH_SOUTH";
        this.timerRemaining = 30;
        this.updatedAt = LocalDateTime.now();
    }

    // Getters & Setters
    public String getJunctionId() { return junctionId; }
    public void setJunctionId(String junctionId) { this.junctionId = junctionId; }
    public String getMode() { return mode; }
    public void setMode(String mode) { this.mode = mode; }
    public String getActivePhase() { return activePhase; }
    public void setActivePhase(String activePhase) { this.activePhase = activePhase; }
    public Integer getTimerRemaining() { return timerRemaining; }
    public void setTimerRemaining(Integer timerRemaining) { this.timerRemaining = timerRemaining; }
    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }

    // Helper methods for Lists
    public List<String> getOutboundGreenList() {
        if (outboundGreen == null || outboundGreen.isBlank()) return List.of();
        return Arrays.asList(outboundGreen.split(","));
    }
    public void setOutboundGreenList(List<String> list) {
        this.outboundGreen = String.join(",", list);
    }

    public List<String> getInboundRedList() {
        if (inboundRed == null || inboundRed.isBlank()) return List.of();
        return Arrays.asList(inboundRed.split(","));
    }
    public void setInboundRedList(List<String> list) {
        this.inboundRed = String.join(",", list);
    }
}