package com.sahaj.controller;

import com.sahaj.service.CrowdEventService;
import com.sahaj.service.SignalCoordinatorService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * Handles simulation trigger and clear endpoints.
 *
 * POST /api/simulate/trigger  — triggers a crowd event at a junction
 * POST /api/simulate/clear    — clears all active events and resets signals
 */
@RestController
@RequestMapping("/api/simulate")
public class SimulationController {

    private final CrowdEventService crowdEventService;
    private final SignalCoordinatorService signalCoordinatorService;

    public SimulationController(CrowdEventService crowdEventService,
                                SignalCoordinatorService signalCoordinatorService) {
        this.crowdEventService = crowdEventService;
        this.signalCoordinatorService = signalCoordinatorService;
    }

    /**
     * POST /api/simulate/trigger
     *
     * Request body:
     * {
     *   "junctionId": "B3",
     *   "simulatedCount": 850,
     *   "eventType": "TEMPLE_POOJA"
     * }
     *
     * Response:
     * {
     *   "eventId": 1,
     *   "score": 82,
     *   "severity": "CRITICAL"
     * }
     */
    @PostMapping("/trigger")
    public ResponseEntity<Map<String, Object>> trigger(@RequestBody Map<String, Object> body) {
        String junctionId    = (String) body.get("junctionId");
        int simulatedCount   = ((Number) body.getOrDefault("simulatedCount", 500)).intValue();
        String eventType     = (String) body.getOrDefault("eventType", "TEMPLE_POOJA");

        if (junctionId == null || junctionId.isBlank()) {
            return ResponseEntity.badRequest()
                .body(Map.of("error", "junctionId is required"));
        }

        Map<String, Object> result = crowdEventService.triggerEvent(junctionId, simulatedCount, eventType);
        return ResponseEntity.ok(result);
    }

    /**
     * POST /api/simulate/clear
     *
     * Clears all active events and resets all signals to default GREEN 30s.
     *
     * Response: { "status": "cleared" }
     */
    @PostMapping("/clear")
    public ResponseEntity<Map<String, Object>> clear() {
        crowdEventService.clearAllEvents();
        signalCoordinatorService.resetAllSignals();
        return ResponseEntity.ok(Map.of("status", "cleared"));
    }
}
