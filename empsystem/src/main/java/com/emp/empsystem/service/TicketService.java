
package com.emp.empsystem.service;

import java.time.LocalDateTime;
import java.time.Month;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

import org.springframework.stereotype.Service;

import com.emp.empsystem.entity.Ticket;
import com.emp.empsystem.repository.TicketRepository;

@Service
public class TicketService {

    private final TicketRepository ticketRepository;

    public TicketService(TicketRepository ticketRepository) {
        this.ticketRepository = ticketRepository;
    }

    // Create or update a ticket
    public Ticket createTicket(Ticket ticket) {
        return ticketRepository.save(ticket);
    }

    // Get all tickets - Admin
    public List<Ticket> getAllTickets() {
        return ticketRepository.findAll();
    }

    // Get ticket by ID
    public Ticket getTicketById(Long id) {
        return ticketRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Ticket not found"));
    }

    // Regular Employee: Get only their own ticket
    public Ticket getEmployeeTicket(Long id, String employeeName) {
        return ticketRepository.findByIdAndCreatedBy(id, employeeName)
                .orElseThrow(() -> new RuntimeException("Ticket not found"));
    }

    // Delete ticket
    public void deleteTicket(Long id) {
        ticketRepository.deleteById(id);
    }

    // Admin dashboard counts
    public long getTotalTickets() {
        return ticketRepository.count();
    }

    public long getOpenTickets() {
        return ticketRepository.countByStatus("OPEN");
    }

    public long getInProgressTickets() {
        return ticketRepository.countByStatus("IN_PROGRESS");
    }

    public long getResolvedTickets() {
        return ticketRepository.countByStatus("RESOLVED");
    }

    // Update ticket status
    public void updateTicketStatus(Long id, String status) {
        Ticket ticket = getTicketById(id);
        ticket.setStatus(status);

        if ("RESOLVED".equals(status)) {
            ticket.setResolvedAt(LocalDateTime.now());
        } else {
            ticket.setResolvedAt(null);
        }

        ticketRepository.save(ticket);
    }

    // Analytics: Prepare monthly or yearly chart data
    public Map<String, Object> getTicketTimeline(String period) {

        TreeMap<String, long[]> timeline = new TreeMap<>();

        if ("year".equalsIgnoreCase(period)) {

            List<Object[]> created =
                    ticketRepository.countTicketsCreatedByYear();

            List<Object[]> resolved =
                    ticketRepository.countTicketsResolvedByYear();

            for (Object[] row : created) {
                String year = String.valueOf(((Number) row[0]).intValue());
                timeline.putIfAbsent(year, new long[2]);
                timeline.get(year)[0] = ((Number) row[1]).longValue();
            }

            for (Object[] row : resolved) {
                String year = String.valueOf(((Number) row[0]).intValue());
                timeline.putIfAbsent(year, new long[2]);
                timeline.get(year)[1] = ((Number) row[1]).longValue();
            }

        } else {

            List<Object[]> created =
                    ticketRepository.countTicketsCreatedByMonth();

            List<Object[]> resolved =
                    ticketRepository.countTicketsResolvedByMonth();

            for (Object[] row : created) {
                int year = ((Number) row[0]).intValue();
                int month = ((Number) row[1]).intValue();

                String key = String.format("%04d-%02d", year, month);

                timeline.putIfAbsent(key, new long[2]);
                timeline.get(key)[0] = ((Number) row[2]).longValue();
            }

            for (Object[] row : resolved) {
                int year = ((Number) row[0]).intValue();
                int month = ((Number) row[1]).intValue();

                String key = String.format("%04d-%02d", year, month);

                timeline.putIfAbsent(key, new long[2]);
                timeline.get(key)[1] = ((Number) row[2]).longValue();
            }
        }

        List<String> labels = new ArrayList<>();
        List<Long> createdCounts = new ArrayList<>();
        List<Long> resolvedCounts = new ArrayList<>();

        for (Map.Entry<String, long[]> entry : timeline.entrySet()) {

            String key = entry.getKey();

            if ("year".equalsIgnoreCase(period)) {
                labels.add(key);
            } else {
                int year = Integer.parseInt(key.substring(0, 4));
                int month = Integer.parseInt(key.substring(5, 7));

                labels.add(Month.of(month).toString().substring(0, 1)
                        + Month.of(month).toString().substring(1).toLowerCase()
                        + " " + year);
            }

            createdCounts.add(entry.getValue()[0]);
            resolvedCounts.add(entry.getValue()[1]);
        }

        Map<String, Object> result = new java.util.HashMap<>();

        result.put("labels", labels);
        result.put("createdCounts", createdCounts);
        result.put("resolvedCounts", resolvedCounts);

        return result;
    }

    // Regular Employee: Tickets created by them
    public List<Ticket> getTicketsCreatedByEmployee(String employeeName) {
        return ticketRepository.findByCreatedBy(employeeName);
    }

    public long getCreatedTicketCount(String employeeName) {
        return ticketRepository.countByCreatedBy(employeeName);
    }

    public long getCreatedOpenTicketCount(String employeeName) {
        return ticketRepository.countByCreatedByAndStatus(employeeName, "OPEN");
    }

    public long getCreatedInProgressTicketCount(String employeeName) {
        return ticketRepository.countByCreatedByAndStatus(employeeName, "IN_PROGRESS");
    }

    public long getCreatedResolvedTicketCount(String employeeName) {
        return ticketRepository.countByCreatedByAndStatus(employeeName, "RESOLVED");
    }

    // IT Support: Tickets assigned to them
    public List<Ticket> getTicketsByEmployee(String employeeName) {
        return ticketRepository.findByAssignedTo(employeeName);
    }

    public long getEmployeeTotalTickets(String employeeName) {
        return ticketRepository.countByAssignedTo(employeeName);
    }

    public long getEmployeeOpenTickets(String employeeName) {
        return ticketRepository.countByAssignedToAndStatus(employeeName, "OPEN");
    }

    public long getEmployeeInProgressTickets(String employeeName) {
        return ticketRepository.countByAssignedToAndStatus(employeeName, "IN_PROGRESS");
    }

    public long getEmployeeResolvedTickets(String employeeName) {
        return ticketRepository.countByAssignedToAndStatus(employeeName, "RESOLVED");
    }
}
