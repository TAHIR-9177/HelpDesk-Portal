
package com.emp.empsystem.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.security.core.Authentication;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.emp.empsystem.entity.Ticket;
import com.emp.empsystem.service.TicketService;
import com.emp.empsystem.service.UserService;
import com.emp.empsystem.service.NotificationService;
import com.emp.empsystem.service.TicketActivityService;

@Controller
public class TicketController {

    private final TicketService ticketService;
    private final UserService userService;
    private final NotificationService notificationService;
    private final TicketActivityService ticketActivityService;

    public TicketController(
            TicketService ticketService,
            UserService userService,
            NotificationService notificationService,
            TicketActivityService ticketActivityService) {

        this.ticketService = ticketService;
        this.userService = userService;
        this.notificationService = notificationService;
        this.ticketActivityService = ticketActivityService;
    }

    // Admin: Display all tickets
    @GetMapping("/tickets")
    public String getAllTickets(Model model) {
        model.addAttribute("tickets", ticketService.getAllTickets());
        return "tickets";
    }

    // Employee: Display new ticket form
    @GetMapping("/tickets/new")
    public String showTicketForm(Model model) {
        model.addAttribute("ticket", new Ticket());
        return "ticket-form";
    }

    // Employee: Create ticket
    @PostMapping("/tickets/save")
    public String saveTicket(
            Ticket ticket,
            Authentication authentication) {

        ticket.setId(null);
        ticket.setCreatedBy(authentication.getName());
        ticket.setAssignedTo(null);
        ticket.setStatus("OPEN");

        Ticket savedTicket = ticketService.createTicket(ticket);

        ticketActivityService.addActivity(
                savedTicket.getId(),
                "Ticket created",
                authentication.getName());

        notificationService.notifyAdmins(
                "New ticket #" + savedTicket.getId()
                        + " created by " + authentication.getName(),
                savedTicket.getId());

        return "redirect:/employee/dashboard";
    }

    // Admin: Open ticket for assignment
    @GetMapping("/tickets/edit/{id}")
    public String editTicket(
            @PathVariable Long id,
            Model model) {

        Ticket ticket = ticketService.getTicketById(id);

        model.addAttribute("ticket", ticket);

        model.addAttribute("employees",
                userService.getAllUsers().stream()
                        .filter(user -> "IT_SUPPORT".equals(user.getRole()))
                        .toList());

        return "ticket-form";
    }

    // Admin: Assign or reassign ticket to IT Support
    @PostMapping("/tickets/update-assignment")
    public String updateTicketAssignment(
            @RequestParam Long id,
            @RequestParam(required = false) String assignedTo,
            RedirectAttributes redirectAttributes) {

        Ticket ticket = ticketService.getTicketById(id);

        String previousAssignedTo = ticket.getAssignedTo();
        String newAssignedTo = null;

        if (assignedTo != null && !assignedTo.trim().isEmpty()) {

            String username = assignedTo.trim();

            boolean validSupportUser = userService.getAllUsers()
                    .stream()
                    .anyMatch(user ->
                            username.equals(user.getUsername())
                                    && "IT_SUPPORT".equals(user.getRole()));

            if (!validSupportUser) {
                redirectAttributes.addFlashAttribute(
                        "error",
                        "Invalid assignment. Select an IT Support account.");

                return "redirect:/tickets/edit/" + id;
            }

            newAssignedTo = username;
            ticket.setAssignedTo(username);

        } else {
            ticket.setAssignedTo(null);
        }

        boolean assignmentChanged =
                newAssignedTo != null
                        && !newAssignedTo.equals(previousAssignedTo);

        // Handle reassignment of reopened tickets
        if (assignmentChanged && "REOPENED".equals(ticket.getStatus())) {

            ticket.setStatus("OPEN");

            ticket.setFeedback(null);
            ticket.setFeedbackComments(null);
            ticket.setFeedbackSubmittedAt(null);
        }

        Ticket savedTicket = ticketService.createTicket(ticket);

        // Record assignment activity and notify IT Support
        if (assignmentChanged) {

            ticketActivityService.addActivity(
                    savedTicket.getId(),
                    "Ticket assigned to " + newAssignedTo
                            + (previousAssignedTo == null
                                    ? ""
                                    : " (reassigned from " + previousAssignedTo + ")"),
                    "Admin");

            notificationService.createNotification(
                    newAssignedTo,
                    "Ticket #" + savedTicket.getId()
                            + " has been assigned to you by Admin.",
                    savedTicket.getId());
        }

        redirectAttributes.addFlashAttribute(
                "success",
                "Ticket assignment updated successfully!");

        return "redirect:/tickets";
    }

    // Admin: Update ticket status
    @PostMapping("/tickets/update-status")
    public String updateTicketStatus(
            @RequestParam Long id,
            @RequestParam String status) {

        if (!status.equals("OPEN")
                && !status.equals("IN_PROGRESS")
                && !status.equals("RESOLVED")) {

            throw new IllegalArgumentException("Invalid ticket status.");
        }

        ticketService.updateTicketStatus(id, status);

        return "redirect:/tickets";
    }

    // Admin: View ticket details and activity history
    @GetMapping("/tickets/view/{id}")
    public String viewTicketDetails(
            @PathVariable Long id,
            Model model) {

        Ticket ticket = ticketService.getTicketById(id);

        model.addAttribute("ticket", ticket);

        model.addAttribute(
                "activities",
                ticketActivityService.getActivities(id));

        return "ticket-details";
    }

    // Admin: Delete ticket
    @PostMapping("/tickets/delete/{id}")
    public String deleteTicket(@PathVariable Long id) {
        ticketService.deleteTicket(id);
        return "redirect:/tickets";
    }

    // Admin Dashboard with Month/Year Timeline
    @GetMapping("/dashboard")
    public String showDashboard(
            @RequestParam(defaultValue = "month") String period,
            Model model) {

        // Validate selected period
        if (!period.equals("month") && !period.equals("year")) {
            period = "month";
        }

        model.addAttribute("totalTickets", ticketService.getTotalTickets());
        model.addAttribute("openTickets", ticketService.getOpenTickets());
        model.addAttribute("inProgressTickets", ticketService.getInProgressTickets());
        model.addAttribute("resolvedTickets", ticketService.getResolvedTickets());

        // Timeline chart data
        model.addAttribute(
                "timeline",
                ticketService.getTicketTimeline(period));

        model.addAttribute("selectedPeriod", period);

        return "dashboard";
    }
}
