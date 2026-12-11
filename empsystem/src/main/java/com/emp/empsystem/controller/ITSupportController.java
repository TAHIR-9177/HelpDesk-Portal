
package com.emp.empsystem.controller;

import java.time.LocalDateTime;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.security.core.Authentication;

import com.emp.empsystem.entity.Ticket;
import com.emp.empsystem.service.TicketService;
import com.emp.empsystem.service.NotificationService;
import com.emp.empsystem.service.TicketActivityService;

@Controller
public class ITSupportController {

    private final TicketService ticketService;
    private final NotificationService notificationService;
    private final TicketActivityService ticketActivityService;

    public ITSupportController(
            TicketService ticketService,
            NotificationService notificationService,
            TicketActivityService ticketActivityService) {

        this.ticketService = ticketService;
        this.notificationService = notificationService;
        this.ticketActivityService = ticketActivityService;
    }

    @GetMapping("/it-support/dashboard")
    public String showDashboard(
            Authentication authentication,
            Model model) {

        String username = authentication.getName();

        model.addAttribute("employeeName", username);
        model.addAttribute("tickets",
                ticketService.getTicketsByEmployee(username));

        model.addAttribute("totalTickets",
                ticketService.getEmployeeTotalTickets(username));

        model.addAttribute("openTickets",
                ticketService.getEmployeeOpenTickets(username));

        model.addAttribute("inProgressTickets",
                ticketService.getEmployeeInProgressTickets(username));

        model.addAttribute("resolvedTickets",
                ticketService.getEmployeeResolvedTickets(username));

        return "it-support-dashboard";
    }

    @PostMapping("/it-support/update-status")
    public String updateTicketStatus(
            @RequestParam Long id,
            @RequestParam String status,
            Authentication authentication) {

        String username = authentication.getName();

        Ticket ticket = ticketService.getTicketById(id);

        // Check that this ticket belongs to the logged-in IT Support user
        if (!username.equals(ticket.getAssignedTo())) {
            throw new RuntimeException(
                    "You are not authorized to update this ticket.");
        }

        // Allow only valid IT Support status updates
        if (!status.equals("OPEN")
                && !status.equals("IN_PROGRESS")
                && !status.equals("RESOLVED")) {

            throw new IllegalArgumentException("Invalid ticket status.");
        }

        String previousStatus = ticket.getStatus();

        if (!status.equals(previousStatus)) {

            ticket.setStatus(status);

            // Record the latest resolution date
            if (status.equals("RESOLVED")) {
                ticket.setResolvedAt(LocalDateTime.now());

                // Clear previous feedback for the new resolution cycle
                ticket.setFeedback(null);
                ticket.setFeedbackComments(null);
                ticket.setFeedbackSubmittedAt(null);

            } else {
                ticket.setResolvedAt(null);
            }

            ticketService.createTicket(ticket);

            // Record the status change
            ticketActivityService.addActivity(
                    ticket.getId(),
                    "Ticket status changed from "
                            + previousStatus + " to " + status,
                    username);

            // Notify the employee
            notificationService.createNotification(
                    ticket.getCreatedBy(),
                    "Your ticket #" + ticket.getId()
                            + " status has been updated to " + status
                            + " by IT Support.",
                    ticket.getId());
        }

        return "redirect:/it-support/dashboard";
    }
}
