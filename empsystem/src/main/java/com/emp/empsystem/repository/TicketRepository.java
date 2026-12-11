
package com.emp.empsystem.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import com.emp.empsystem.entity.Ticket;

import java.util.List;
import java.util.Optional;

@Repository
public interface TicketRepository extends JpaRepository<Ticket, Long> {

    // Count tickets by status
    long countByStatus(String status);

    // IT Support: Find tickets assigned to them
    List<Ticket> findByAssignedTo(String assignedTo);

    long countByAssignedTo(String assignedTo);

    long countByAssignedToAndStatus(String assignedTo, String status);

    // Regular Employee: Find tickets created by them
    List<Ticket> findByCreatedBy(String createdBy);

    long countByCreatedBy(String createdBy);

    long countByCreatedByAndStatus(String createdBy, String status);

    // Regular Employee: Find their own ticket using ID
    Optional<Ticket> findByIdAndCreatedBy(Long id, String createdBy);

    // Delete IT Support assignment without deleting ticket history
    @Modifying
    @Transactional
    @Query("UPDATE Ticket t SET t.assignedTo = NULL WHERE t.assignedTo = :username")
    void unassignTicketsByUsername(@Param("username") String username);

    // Analytics: Tickets created per month
    @Query(value = """
            SELECT YEAR(created_at), MONTH(created_at), COUNT(*)
            FROM tickets
            WHERE created_at IS NOT NULL
            GROUP BY YEAR(created_at), MONTH(created_at)
            ORDER BY YEAR(created_at), MONTH(created_at)
            """, nativeQuery = true)
    List<Object[]> countTicketsCreatedByMonth();

    // Analytics: Tickets resolved per month
    @Query(value = """
            SELECT YEAR(resolved_at), MONTH(resolved_at), COUNT(*)
            FROM tickets
            WHERE resolved_at IS NOT NULL
            GROUP BY YEAR(resolved_at), MONTH(resolved_at)
            ORDER BY YEAR(resolved_at), MONTH(resolved_at)
            """, nativeQuery = true)
    List<Object[]> countTicketsResolvedByMonth();

    // Analytics: Tickets created per year
    @Query(value = """
            SELECT YEAR(created_at), COUNT(*)
            FROM tickets
            WHERE created_at IS NOT NULL
            GROUP BY YEAR(created_at)
            ORDER BY YEAR(created_at)
            """, nativeQuery = true)
    List<Object[]> countTicketsCreatedByYear();

    // Analytics: Tickets resolved per year
    @Query(value = """
            SELECT YEAR(resolved_at), COUNT(*)
            FROM tickets
            WHERE resolved_at IS NOT NULL
            GROUP BY YEAR(resolved_at)
            ORDER BY YEAR(resolved_at)
            """, nativeQuery = true)
    List<Object[]> countTicketsResolvedByYear();

}
