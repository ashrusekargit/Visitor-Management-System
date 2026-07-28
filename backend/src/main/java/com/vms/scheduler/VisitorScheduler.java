package com.vms.scheduler;

import com.vms.entity.Visitor;
import com.vms.entity.enums.VisitorStatus;
import com.vms.repository.VisitorRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.util.List;

@Slf4j
@Component
@RequiredArgsConstructor
public class VisitorScheduler {

    private final VisitorRepository visitorRepository;

    @Scheduled(cron = "0 0 1 * * ?") // Runs every night at 1 AM
    public void autoExpirePastVisits() {
        log.info("Running automated task: Auto-expiring past unfulfilled visitor passes...");
        LocalDate yesterday = LocalDate.now().minusDays(1);
        List<Visitor> pendingPastVisitors = visitorRepository.findByVisitDateAndStatus(yesterday, VisitorStatus.PENDING);
        List<Visitor> approvedPastVisitors = visitorRepository.findByVisitDateAndStatus(yesterday, VisitorStatus.APPROVED);

        for (Visitor v : pendingPastVisitors) {
            v.setStatus(VisitorStatus.EXPIRED);
            visitorRepository.save(v);
        }
        for (Visitor v : approvedPastVisitors) {
            v.setStatus(VisitorStatus.EXPIRED);
            visitorRepository.save(v);
        }
        log.info("Auto-expired {} pending and {} approved past visits.", pendingPastVisitors.size(), approvedPastVisitors.size());
    }
}
