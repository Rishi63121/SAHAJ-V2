package com.sahaj.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "crowd_event")
public class CrowdEvent {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "junction_id", length = 3)
    private String junctionId;

    @Column(name = "initial_score")
    private Integer initialScore;

    @Column(name = "current_score")
    private Integer currentScore;

    @Column(name = "severity", length = 20)
    private String severity; // CLEAR / MODERATE / HIGH / CRITICAL

    @Column(name = "triggered_at")
    private LocalDateTime triggeredAt;

    @Column(name = "resolved_at")
    private LocalDateTime resolvedAt;

    @Column(name = "is_active")
    private Boolean isActive;

    @Column(name = "event_type", length = 30)
    private String eventType;

    public CrowdEvent() {}

    public CrowdEvent(String junctionId, Integer initialScore, Integer currentScore,
                      String severity, String eventType) {
        this.junctionId = junctionId;
        this.initialScore = initialScore;
        this.currentScore = currentScore;
        this.severity = severity;
        this.eventType = eventType;
        this.triggeredAt = LocalDateTime.now();
        this.isActive = true;
    }

    // Getters & Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getJunctionId() { return junctionId; }
    public void setJunctionId(String junctionId) { this.junctionId = junctionId; }

    public Integer getInitialScore() { return initialScore; }
    public void setInitialScore(Integer initialScore) { this.initialScore = initialScore; }

    public Integer getCurrentScore() { return currentScore; }
    public void setCurrentScore(Integer currentScore) { this.currentScore = currentScore; }

    public String getSeverity() { return severity; }
    public void setSeverity(String severity) { this.severity = severity; }

    public LocalDateTime getTriggeredAt() { return triggeredAt; }
    public void setTriggeredAt(LocalDateTime triggeredAt) { this.triggeredAt = triggeredAt; }

    public LocalDateTime getResolvedAt() { return resolvedAt; }
    public void setResolvedAt(LocalDateTime resolvedAt) { this.resolvedAt = resolvedAt; }

    public Boolean getIsActive() { return isActive; }
    public void setIsActive(Boolean isActive) { this.isActive = isActive; }

    public String getEventType() { return eventType; }
    public void setEventType(String eventType) { this.eventType = eventType; }
}
