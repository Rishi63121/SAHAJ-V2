package com.sahaj.service;

import com.sahaj.model.CrowdEvent;
import com.sahaj.model.Junction;
import com.sahaj.repository.CrowdEventRepository;
import com.sahaj.repository.JunctionRepository;
import org.springframework.stereotype.Service;

import java.util.*;

@Service
public class HeatmapService {

    private final CrowdEventRepository crowdEventRepository;
    private final JunctionRepository junctionRepository;

    public HeatmapService(CrowdEventRepository crowdEventRepository,
                          JunctionRepository junctionRepository) {
        this.crowdEventRepository = crowdEventRepository;
        this.junctionRepository = junctionRepository;
    }

    public List<Map<String, Object>> computeHeatmapPoints() {
        List<CrowdEvent> activeEvents = crowdEventRepository.findByIsActiveTrue();
        List<Junction> junctions = junctionRepository.findAll();

        // Quick lookup for junctions
        Map<String, Junction> junctionMap = new HashMap<>();
        for (Junction j : junctions) {
            junctionMap.put(j.getId(), j);
        }

        Map<String, Double> intensityMap = new HashMap<>();

        for (CrowdEvent event : activeEvents) {
            double sourceIntensity = event.getCurrentScore() / 100.0;
            Junction source = junctionMap.get(event.getJunctionId());

            if (source == null) continue;

            for (Junction current : junctions) {
                // NEW V2 LOGIC: Calculate Manhattan distance using the Grid!
                int dx = current.getGridX() - source.getGridX();
                int dy = current.getGridY() - source.getGridY();
                int distance = Math.abs(dx) + Math.abs(dy);

                double intensity;
                if (distance == 0) {
                    intensity = sourceIntensity;
                } else {
                    intensity = sourceIntensity * (1.0 - (distance * 0.25));
                }

                if (intensity > 0) {
                    intensityMap.merge(current.getId(), intensity, Math::max);
                }
            }
        }

        List<Map<String, Object>> heatmapPoints = new ArrayList<>();
        for (Map.Entry<String, Double> entry : intensityMap.entrySet()) {
            Junction junction = junctionMap.get(entry.getKey());
            if (junction == null) continue;

            Map<String, Object> point = new LinkedHashMap<>();
            point.put("lat", junction.getLatitude());
            point.put("lng", junction.getLongitude());
            point.put("intensity", Math.round(entry.getValue() * 100.0) / 100.0);
            heatmapPoints.add(point);
        }

        return heatmapPoints;
    }
}