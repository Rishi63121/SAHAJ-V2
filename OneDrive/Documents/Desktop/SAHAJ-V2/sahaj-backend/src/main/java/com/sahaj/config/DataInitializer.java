package com.sahaj.config;

import com.sahaj.model.Junction;
import com.sahaj.model.SignalState;
import com.sahaj.repository.JunctionRepository;
import com.sahaj.repository.SignalStateRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

@Component
public class DataInitializer implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(DataInitializer.class);

    private final JunctionRepository junctionRepository;
    private final SignalStateRepository signalStateRepository;

    public DataInitializer(JunctionRepository junctionRepository, SignalStateRepository signalStateRepository) {
        this.junctionRepository = junctionRepository;
        this.signalStateRepository = signalStateRepository;
    }

    @Override
    public void run(String... args) {
        seedJunctions();
        seedSignalStates();
    }

    private void seedJunctions() {
        if (junctionRepository.count() > 0) return;

        // Grid Mapping: Columns 1-4 are X (0-3), Rows A-D are Y (0-3)
        List<Junction> junctions = List.of(
                new Junction("A1", "Ashoka Pillar", 12.9279, 77.5826, "NORMAL", "A2,B1", 0, 0),
                new Junction("A2", "11th Main 1st Cross", 12.9279, 77.5856, "NORMAL", "A1,A3,B2", 1, 0),
                new Junction("A3", "11th Main 4th Cross", 12.9279, 77.5886, "TEMPLE_APPROACH", "A2,A4,B3", 2, 0),
                new Junction("A4", "Madhavan Park", 12.9279, 77.5916, "NORMAL", "A3,B4", 3, 0),

                new Junction("B1", "10th Main 3rd Block", 12.9259, 77.5826, "NORMAL", "A1,B2,C1", 0, 1),
                new Junction("B2", "11th Main 27th Cross", 12.9259, 77.5856, "NORMAL", "B1,B3,A2,C2", 1, 1),
                new Junction("B3", "Temple North Gate", 12.9259, 77.5886, "TEMPLE_ZONE", "B2,B4,A3,C3", 2, 1),
                new Junction("B4", "18th Main Junction", 12.9259, 77.5916, "NORMAL", "B3,A4,C4", 3, 1),

                new Junction("C1", "4th Block Bus Stand", 12.9239, 77.5826, "NORMAL", "B1,C2,D1", 0, 2),
                new Junction("C2", "11th Main 30th Cross", 12.9239, 77.5856, "NORMAL", "C1,C3,B2,D2", 1, 2),
                new Junction("C3", "Temple South Gate", 12.9239, 77.5886, "TEMPLE_ZONE", "C2,C4,B3,D3", 2, 2),
                new Junction("C4", "22nd Main 4th Block", 12.9239, 77.5916, "NORMAL", "C3,B4,D4", 3, 2),

                new Junction("D1", "Jayanagar Post Office", 12.9219, 77.5826, "NORMAL", "C1,D2", 0, 3),
                new Junction("D2", "5th Block Circle", 12.9219, 77.5856, "NORMAL", "D1,D3,C2", 1, 3),
                new Junction("D3", "9th Main 38th Cross", 12.9219, 77.5886, "NORMAL", "D2,D4,C3", 2, 3),
                new Junction("D4", "Bangalore South Hosp", 12.9219, 77.5916, "NORMAL", "D3,C4", 3, 3)
        );
        junctionRepository.saveAll(junctions);
    }

    private void seedSignalStates() {
        if (signalStateRepository.count() > 0) return;
        List<SignalState> states = new ArrayList<>();

        for (Junction j : junctionRepository.findAll()) {
            SignalState state = new SignalState(j.getId());

            // Create a staggered checkerboard pattern based on grid coordinates
            boolean isNorthSouth = (j.getGridX() + j.getGridY()) % 2 == 0;
            state.setActivePhase(isNorthSouth ? "NORTH_SOUTH" : "EAST_WEST");

            // Stagger the initial timers so they don't all flip to 30 at the same time
            int staggeredTimer = 5 + ((j.getGridX() * 7 + j.getGridY() * 3) % 25);
            state.setTimerRemaining(staggeredTimer);

            states.add(state);
        }
        signalStateRepository.saveAll(states);
    }
}