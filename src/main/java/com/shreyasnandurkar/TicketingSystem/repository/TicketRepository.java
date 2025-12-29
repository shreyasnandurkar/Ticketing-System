package com.shreyasnandurkar.TicketingSystem.repository;

import com.shreyasnandurkar.TicketingSystem.entity.Ticket;
import com.shreyasnandurkar.TicketingSystem.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.UUID;

public interface TicketRepository extends JpaRepository<Ticket, UUID>, JpaSpecificationExecutor<Ticket> {

    List<Ticket> findByUser(User user);

    @Query("SELECT t FROM Ticket t WHERE t.assignee = :agent OR t.assignee IS NULL")
    List<Ticket> findByAssigneeOrAssigneeIsNull(@Param("agent") User agent);
}
