
package com.emp.empsystem.controller;

import java.time.LocalDateTime;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import org.springframework.security.core.Authentication;

import com.emp.empsystem.service.TicketService;
import com.emp.empsystem.service.UserService;
import com.emp.empsystem.service.TicketActivityService;
import com.emp.empsystem.service.NotificationService;

@Controller
public class EmployeeController {

    private final TicketService ticketService;
    private final UserService userService;
    private final TicketActivityService ticketActivityService;
    private final NotificationService notificationService;

    public EmployeeController(
            TicketService ticketService,
            UserService userService,
            TicketActivityService ticketActivityService,
            NotificationService notificationService) {

        this.ticketService = ticketService;
        this.userService = userService;
        this.ticketActivityService = ticketActivityService;
        this.notificationService = notificationService;
    }

    // Regular Employee Dashboard
    @GetMapping("/employee/dashboard")
    public String employeeDashboard(
            Authentication authentication,
            Model model) {

        String employee = authentication.getName();

        model.addAttribute("employeeName", employee);

        model.addAttribute("tickets",
                ticketService.getTicketsCreatedByEmployee(employee));

        model.addAttribute("totalTickets",
                ticketService.getCreatedTicketCount(employee));

        model.addAttribute("openTickets",
                ticketService.getCreatedOpenTicketCount(employee));

        model.addAttribute("inProgressTickets",
                ticketService.getCreatedInProgressTicketCount(employee));

        model.addAttribute("resolvedTickets",
                ticketService.getCreatedResolvedTicketCount(employee));

        return "employee-dashboard";
    }

    // Employee: View their own ticket details
    @GetMapping("/employee/tickets/{id}")
    public String viewEmployeeTicket(
            @PathVariable Long id,
            Authentication authentication,
            Model model) {

        String employee = authentication.getName();

        var ticket = ticketService.getEmployeeTicket(id, employee);

        model.addAttribute("ticket", ticket);
        model.addAttribute("employeeName", employee);

        model.addAttribute("activities",
                ticketActivityService.getActivities(id));

        return "employee-ticket-details";
    }

    // Employee: Submit resolution feedback
    @PostMapping("/employee/tickets/feedback")
    public String submitFeedback(
            @RequestParam Long ticketId,
            @RequestParam String feedback,
            @RequestParam(required = false) String feedbackComments,
            Authentication authentication,
            RedirectAttributes redirectAttributes) {

        String employee = authentication.getName();

        try {

            var ticket = ticketService.getEmployeeTicket(ticketId, employee);

            if (!"RESOLVED".equals(ticket.getStatus())) {
                redirectAttributes.addFlashAttribute(
                        "error",
                        "Feedback can only be submitted for resolved tickets.");

                return "redirect:/employee/tickets/" + ticketId;
            }

            if (ticket.getFeedback() != null) {
                redirectAttributes.addFlashAttribute(
                        "error",
                        "Feedback has already been submitted.");

                return "redirect:/employee/tickets/" + ticketId;
            }

            if (!"YES".equals(feedback) && !"NO".equals(feedback)) {
                redirectAttributes.addFlashAttribute(
                        "error",
                        "Please select a valid feedback option.");

                return "redirect:/employee/tickets/" + ticketId;
            }

            ticket.setFeedback(feedback);

            ticket.setFeedbackComments(
                    feedbackComments == null
                            ? ""
                            : feedbackComments.trim());

            ticket.setFeedbackSubmittedAt(LocalDateTime.now());

            if ("YES".equals(feedback)) {

                ticket.setStatus("CLOSED");

                ticketActivityService.addActivity(
                        ticketId,
                        "Employee confirmed that the issue was solved. Ticket closed.",
                        employee);

            } else {

                ticket.setStatus("REOPENED");

                ticket.setResolvedAt(null);
                ticket.setAssignedTo(null);

                ticketActivityService.addActivity(
                        ticketId,
                        "Employee reported that the issue was not solved. "
                                + "Ticket returned to Admin for reassignment.",
                        employee);
            }

            ticketService.createTicket(ticket);

            if ("NO".equals(feedback)) {

                notificationService.notifyAdmins(
                        "Ticket #" + ticketId
                                + " was reopened by " + employee
                                + ". The issue is not solved and needs reassignment.",
                        ticketId);
            }

            redirectAttributes.addFlashAttribute(
                    "success",
                    "Your feedback has been submitted successfully!");

        } catch (RuntimeException e) {

            redirectAttributes.addFlashAttribute(
                    "error",
                    "Unable to submit feedback: " + e.getMessage());
        }

        return "redirect:/employee/tickets/" + ticketId;
    }

    // Admin: Display employee management page
    @GetMapping("/admin/employees")
    public String showEmployees(Model model) {

        model.addAttribute("employees",
                userService.getAllUsers().stream()
                        .filter(user -> !"ADMIN".equals(user.getRole()))
                        .toList());

        return "employees";
    }

    // Admin: Add regular employee
    @PostMapping("/admin/employees/add")
    public String addEmployee(
            @RequestParam String username,
            @RequestParam String password,
            RedirectAttributes redirectAttributes) {

        try {

            userService.addEmployee(username, password);

            redirectAttributes.addFlashAttribute(
                    "success",
                    "Regular employee added successfully!");

        } catch (RuntimeException e) {

            redirectAttributes.addFlashAttribute(
                    "error",
                    e.getMessage());
        }

        return "redirect:/admin/employees";
    }

    // Admin: Add IT Support staff
    @PostMapping("/admin/employees/add-support")
    public String addITSupport(
            @RequestParam String username,
            @RequestParam String password,
            RedirectAttributes redirectAttributes) {

        try {

            userService.addITSupport(username, password);

            redirectAttributes.addFlashAttribute(
                    "success",
                    "IT Support staff added successfully!");

        } catch (RuntimeException e) {

            redirectAttributes.addFlashAttribute(
                    "error",
                    e.getMessage());
        }

        return "redirect:/admin/employees";
    }

    // Admin: Delete Employee or IT Support account
    @PostMapping("/admin/employees/delete/{id}")
    public String deleteEmployee(
            @PathVariable Long id,
            RedirectAttributes redirectAttributes) {

        try {

            userService.deleteUser(id);

            redirectAttributes.addFlashAttribute(
                    "success",
                    "Employee account deleted successfully!");

        } catch (RuntimeException e) {

            redirectAttributes.addFlashAttribute(
                    "error",
                    e.getMessage());
        }

        return "redirect:/admin/employees";
    }
}
