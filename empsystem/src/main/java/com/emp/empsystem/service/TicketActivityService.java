
package com.emp.empsystem.service;

import java.util.List;

import org.springframework.stereotype.Service;

import com.emp.empsystem.entity.TicketActivity;
import com.emp.empsystem.repository.TicketActivityRepository;

@Service
public class TicketActivityService {

    private final TicketActivityRepository activityRepository;

    public TicketActivityService(
            TicketActivityRepository activityRepository) {
        this.activityRepository = activityRepository;
    }

    public void addActivity(
            Long ticketId,
            String action,
            String performedBy) {

        TicketActivity activity = new TicketActivity();

        activity.setTicketId(ticketId);
        activity.setAction(action);
        activity.setPerformedBy(performedBy);

        activityRepository.save(activity);
    }

    public List<TicketActivity> getActivities(Long ticketId) {
        return activityRepository
                .findByTicketIdOrderByCreatedAtDesc(ticketId);
    }
}
