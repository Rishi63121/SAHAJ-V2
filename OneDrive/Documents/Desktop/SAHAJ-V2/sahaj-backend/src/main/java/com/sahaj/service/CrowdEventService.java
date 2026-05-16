package com.sahaj.service;

import com.sahaj.model.CrowdEvent;
import com.sahaj.repository.CrowdEventRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class CrowdEventService {

    private static final Logger log = LoggerFactory.getLogger(CrowdEventService.class);

    @Value("${fastapi.url}")
    private String fastapiUrl;

    private final CrowdEventRepository crowdEventRepository;
    private final RestTemplate restTemplate;

    // NEW: Injecting the Coordinator so we can trigger a staggered reset
    private final SignalCoordinatorService signalCoordinatorService;

    public CrowdEventService(CrowdEventRepository crowdEventRepository,
                             RestTemplate restTemplate,
                             SignalCoordinatorService signalCoordinatorService) {
        this.crowdEventRepository = crowdEventRepository;
        this.restTemplate = restTemplate;
        this.signalCoordinatorService = signalCoordinatorService;
    }

    public Map<String, Object> triggerEvent(String junctionId, int simulatedCount, String eventType) {
        List<CrowdEvent> existing = crowdEventRepository.findByJunctionIdAndIsActiveTrue(junctionId);
        for (CrowdEvent e : existing) {
            e.setIsActive(false);
            e.setResolvedAt(LocalDateTime.now());
        }
        if (!existing.isEmpty()) crowdEventRepository.saveAll(existing);

        Map<String, Object> mlResult = callFastApiPredict(junctionId, simulatedCount, eventType);
        int score = ((Number) mlResult.getOrDefault("score", 50)).intValue();
        String severity = (String) mlResult.getOrDefault("severity", "MODERATE");

        CrowdEvent event = new CrowdEvent(junctionId, score, score, severity, eventType);
        event = crowdEventRepository.save(event);

        log.info("Crowd event triggered: junction={}, score={}, severity={}", junctionId, score, severity);

        Map<String, Object> response = new HashMap<>();
        response.put("eventId", event.getId());
        response.put("score", score);
        response.put("severity", severity);
        return response;
    }

    public void clearAllEvents() {
        List<CrowdEvent> active = crowdEventRepository.findByIsActiveTrue();
        for (CrowdEvent e : active) {
            e.setIsActive(false);
            e.setResolvedAt(LocalDateTime.now());
        }
        crowdEventRepository.saveAll(active);
        log.info("Cleared {} active crowd events.", active.size());
    }

    public void decrementScores() {
        List<CrowdEvent> activeEvents = crowdEventRepository.findByIsActiveTrue();

        for (CrowdEvent event : activeEvents) {
            int currentScore = event.getCurrentScore();
            String severity = event.getSeverity();

            int decrement = switch (severity) {
                case "CRITICAL" -> 4;
                case "HIGH"     -> 3;
                case "MODERATE" -> 2;
                default         -> 2;
            };

            int newScore = Math.max(0, currentScore - decrement);
            event.setCurrentScore(newScore);
            event.setSeverity(scoreToSeverity(newScore));

            // THE FIX: If the score drops into the "CLEAR" zone, resolve it
            // and forcefully rebuild the staggered traffic lights!
            if (newScore <= 25) {
                event.setIsActive(false);
                event.setResolvedAt(LocalDateTime.now());

                // Magically restores the random, out-of-sync traffic timers!
                signalCoordinatorService.resetAllSignals();
            }
        }

        crowdEventRepository.saveAll(activeEvents);
    }

    @SuppressWarnings("unchecked")
    private Map<String, Object> callFastApiPredict(String junctionId, int simulatedCount, String eventType) {
        try {
            String url = fastapiUrl + "/predict";

            Map<String, Object> requestBody = new HashMap<>();
            requestBody.put("junction_id", junctionId);
            requestBody.put("simulated_count", simulatedCount);
            requestBody.put("hour_of_day", java.time.LocalTime.now().getHour());
            requestBody.put("is_weekend", isWeekend());
            requestBody.put("is_festival", false);
            requestBody.put("event_type_enc", encodeEventType(eventType));
            requestBody.put("zone_type_enc", 2); // TEMPLE_ZONE

            Map<String, Object> response = restTemplate.postForObject(url, requestBody, Map.class);
            if (response != null) return response;
        } catch (Exception e) {
            log.warn("FastAPI unavailable, using fallback score calculation. Error: {}", e.getMessage());
        }

        return fallbackScore(simulatedCount, eventType);
    }

    private Map<String, Object> fallbackScore(int simulatedCount, String eventType) {
        double base = Math.min(simulatedCount / 20.0, 100.0);
        if ("TEMPLE_POOJA".equals(eventType)) base *= 1.3;
        if ("PROCESSION".equals(eventType))   base *= 1.4;
        if ("MARKET_DAY".equals(eventType))   base *= 1.1;
        if (isWeekend()) base *= 1.2;
        int score = (int) Math.min(Math.round(base), 100);

        Map<String, Object> result = new HashMap<>();
        result.put("score", score);
        result.put("severity", scoreToSeverity(score));
        result.put("confidence", 0.75);
        return result;
    }

    private String scoreToSeverity(int score) {
        if (score >= 76) return "CRITICAL";
        if (score >= 51) return "HIGH";
        if (score >= 26) return "MODERATE";
        return "CLEAR";
    }

    private int encodeEventType(String eventType) {
        return switch (eventType) {
            case "TEMPLE_POOJA" -> 1;
            case "MARKET_DAY"   -> 2;
            case "PROCESSION"   -> 3;
            default             -> 0;
        };
    }

    private boolean isWeekend() {
        java.time.DayOfWeek day = java.time.LocalDate.now().getDayOfWeek();
        return day == java.time.DayOfWeek.SATURDAY || day == java.time.DayOfWeek.SUNDAY;
    }
}