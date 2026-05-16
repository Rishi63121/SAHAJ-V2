package com.sahaj.controller;

import com.sahaj.model.CrowdEvent;
import com.sahaj.model.Junction;
import com.sahaj.model.SignalState;
import com.sahaj.repository.CrowdEventRepository;
import com.sahaj.repository.JunctionRepository;
import com.sahaj.repository.SignalStateRepository;
import com.sahaj.service.HeatmapService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.Instant;
import java.util.*;

@RestController
@RequestMapping("/api")
public class StateController {

    private final JunctionRepository junctionRepository;
    private final CrowdEventRepository crowdEventRepository;
    private final SignalStateRepository signalStateRepository;
    private final HeatmapService heatmapService;

    public StateController(JunctionRepository junctionRepository,
                           CrowdEventRepository crowdEventRepository,
                           SignalStateRepository signalStateRepository,
                           HeatmapService heatmapService) {
        this.junctionRepository = junctionRepository;
        this.crowdEventRepository = crowdEventRepository;
        this.signalStateRepository = signalStateRepository;
        this.heatmapService = heatmapService;
    }

    @GetMapping("/state")
    public ResponseEntity<Map<String, Object>> getState() {
        List<CrowdEvent> activeEvents = crowdEventRepository.findByIsActiveTrue();
        List<SignalState> signalStates = signalStateRepository.findAll();

        Map<String, Object> junctionStates = new LinkedHashMap<>();
        for (SignalState s : signalStates) {
            Map<String, Object> stateData = new LinkedHashMap<>();
            stateData.put("mode", s.getMode());
            stateData.put("activePhase", s.getActivePhase());
            stateData.put("outboundGreen", s.getOutboundGreenList());
            stateData.put("inboundRed", s.getInboundRedList());
            stateData.put("timerRemaining", s.getTimerRemaining());
            junctionStates.put(s.getJunctionId(), stateData);
        }

        List<Map<String, Object>> eventList = new ArrayList<>();
        for (CrowdEvent e : activeEvents) {
            Map<String, Object> eventData = new LinkedHashMap<>();
            eventData.put("junctionId", e.getJunctionId());
            eventData.put("score", e.getCurrentScore());
            eventData.put("severity", e.getSeverity());
            eventList.add(eventData);
        }

        String systemStatus = activeEvents.isEmpty() ? "CLEAR" : "ACTIVE";

        Map<String, Object> response = new LinkedHashMap<>();
        response.put("timestamp", Instant.now().toString());
        response.put("activeEvents", eventList);
        response.put("junctionStates", junctionStates);
        response.put("heatmapPoints", heatmapService.computeHeatmapPoints());
        response.put("systemStatus", systemStatus);

        return ResponseEntity.ok(response);
    }

    @GetMapping("/junctions")
    public ResponseEntity<List<Map<String, Object>>> getJunctions() {
        List<Junction> junctions = junctionRepository.findAll();
        List<Map<String, Object>> result = new ArrayList<>();
        for (Junction j : junctions) {
            Map<String, Object> data = new LinkedHashMap<>();
            data.put("id", j.getId());
            data.put("name", j.getName());
            data.put("latitude", j.getLatitude());
            data.put("longitude", j.getLongitude());
            data.put("zoneType", j.getZoneType());
            result.add(data);
        }
        return ResponseEntity.ok(result);
    }
}