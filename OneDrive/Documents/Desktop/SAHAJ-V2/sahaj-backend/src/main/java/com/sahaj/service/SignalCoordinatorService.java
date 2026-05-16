package com.sahaj.service;

import com.sahaj.model.CrowdEvent;
import com.sahaj.model.Junction;
import com.sahaj.model.SignalState;
import com.sahaj.repository.CrowdEventRepository;
import com.sahaj.repository.JunctionRepository;
import com.sahaj.repository.SignalStateRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.*;

@Service
public class SignalCoordinatorService {

    private final JunctionRepository junctionRepository;
    private final CrowdEventRepository crowdEventRepository;
    private final SignalStateRepository signalStateRepository;

    public SignalCoordinatorService(JunctionRepository junctionRepository,
                                    CrowdEventRepository crowdEventRepository,
                                    SignalStateRepository signalStateRepository) {
        this.junctionRepository = junctionRepository;
        this.crowdEventRepository = crowdEventRepository;
        this.signalStateRepository = signalStateRepository;
    }

    public void recomputeAll() {
        List<Junction> allJunctions = junctionRepository.findAll();
        List<SignalState> states = signalStateRepository.findAll();

        // Fast lookup map
        Map<String, Junction> junctionMap = new HashMap<>();
        for (Junction j : allJunctions) {
            junctionMap.put(j.getId(), j);
        }

        // STEP 1: Always advance the standard background clock for EVERY junction
        for (SignalState state : states) {
            int timer = (state.getTimerRemaining() != null) ? state.getTimerRemaining() - 2 : 0;

            if (timer <= 0) {
                // Swap phases when timer hits 0
                state.setActivePhase("NORTH_SOUTH".equals(state.getActivePhase()) ? "EAST_WEST" : "NORTH_SOUTH");
                timer = 30; // Reset to 30s cycle
            }

            state.setTimerRemaining(timer);
            state.setMode("STANDARD");

            // Map standard realistic traffic lights
            if ("NORTH_SOUTH".equals(state.getActivePhase())) {
                state.setOutboundGreenList(List.of("NORTH", "SOUTH"));
                state.setInboundRedList(List.of("EAST", "WEST"));
            } else {
                state.setOutboundGreenList(List.of("EAST", "WEST"));
                state.setInboundRedList(List.of("NORTH", "SOUTH"));
            }
        }

        // STEP 2: If there is an active event, OVERWRITE the affected junctions
        List<CrowdEvent> activeEvents = crowdEventRepository.findByIsActiveTrue();
        if (!activeEvents.isEmpty()) {
            CrowdEvent primaryEvent = activeEvents.get(0);
            Junction source = junctionMap.get(primaryEvent.getJunctionId());

            if (source != null) {
                for (SignalState state : states) {
                    Junction current = junctionMap.get(state.getJunctionId());
                    if (current == null) continue;

                    if (current.getId().equals(source.getId())) {
                        // RULE 1: Source Junction is fully locked for vehicles
                        state.setMode("SOURCE_HOLD");
                        state.setOutboundGreenList(List.of("NORTH", "SOUTH", "EAST", "WEST"));
                        state.setInboundRedList(List.of("NORTH", "SOUTH", "EAST", "WEST"));
                        state.setTimerRemaining(primaryEvent.getCurrentScore());
                    } else {
                        // RULE 2: Surrounding Junctions - Calculate Vector
                        int dx = current.getGridX() - source.getGridX();
                        int dy = current.getGridY() - source.getGridY();
                        int distance = Math.abs(dx) + Math.abs(dy);

                        if (distance <= 3) {
                            state.setMode("DISPERSAL");
                            state.setTimerRemaining(primaryEvent.getCurrentScore());

                            List<String> greens = new ArrayList<>();
                            List<String> reds = new ArrayList<>();

                            // Push traffic AWAY from source. Block traffic going TOWARDS source.
                            if (dx > 0) { greens.add("EAST"); reds.add("WEST"); }
                            if (dx < 0) { greens.add("WEST"); reds.add("EAST"); }
                            if (dy > 0) { greens.add("SOUTH"); reds.add("NORTH"); }
                            if (dy < 0) { greens.add("NORTH"); reds.add("SOUTH"); }

                            state.setOutboundGreenList(greens);
                            state.setInboundRedList(reds);
                        }
                        // Distance > 3 junctions naturally keep the STANDARD mode from Step 1
                    }
                }
            }
        }

        // STEP 3: Save all changes
        for (SignalState state : states) {
            state.setUpdatedAt(LocalDateTime.now());
        }
        signalStateRepository.saveAll(states);
    }

    public void resetAllSignals() {
        // Restores the exact staggered checkerboard pattern
        List<SignalState> states = signalStateRepository.findAll();
        for (SignalState state : states) {
            Junction j = junctionRepository.findById(state.getJunctionId()).orElse(null);
            if (j != null) {
                boolean isNorthSouth = (j.getGridX() + j.getGridY()) % 2 == 0;
                state.setActivePhase(isNorthSouth ? "NORTH_SOUTH" : "EAST_WEST");
                int staggeredTimer = 5 + ((j.getGridX() * 7 + j.getGridY() * 3) % 25);
                state.setTimerRemaining(staggeredTimer);
                state.setMode("STANDARD");
            }
        }
        signalStateRepository.saveAll(states);
    }
}