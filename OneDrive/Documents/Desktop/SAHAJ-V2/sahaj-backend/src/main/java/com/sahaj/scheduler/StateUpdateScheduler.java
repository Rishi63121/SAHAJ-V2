package com.sahaj.scheduler;

import com.sahaj.service.CrowdEventService;
import com.sahaj.service.HeatmapService;
import com.sahaj.service.SignalCoordinatorService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

/**
 * Core scheduler that drives the SAHAJ auto-dispersal loop.
 *
 * Every 2 seconds:
 *  1. Decrement scores of all active events (per Section 4.3 rates)
 *  2. Mark resolved events if score <= 0
 *  3. Recompute all junction signal states via BFS + timing rules
 *  4. Heatmap is computed on-demand in GET /api/state (no DB store needed)
 */
@Component
public class StateUpdateScheduler {

    private static final Logger log = LoggerFactory.getLogger(StateUpdateScheduler.class);

    private final CrowdEventService crowdEventService;
    private final SignalCoordinatorService signalCoordinatorService;

    public StateUpdateScheduler(CrowdEventService crowdEventService,
                                SignalCoordinatorService signalCoordinatorService) {
        this.crowdEventService = crowdEventService;
        this.signalCoordinatorService = signalCoordinatorService;
    }

    @Scheduled(fixedDelay = 2000)
    public void updateState() {
        try {
            // 1. Decrement scores and resolve finished events
            crowdEventService.decrementScores();

            // 2. Recompute all signal states based on current active events
            signalCoordinatorService.recomputeAll();

        } catch (Exception e) {
            log.error("Error in StateUpdateScheduler: {}", e.getMessage(), e);
        }
    }
}
