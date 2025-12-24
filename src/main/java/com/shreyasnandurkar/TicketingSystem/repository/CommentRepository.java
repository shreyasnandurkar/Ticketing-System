package com.shreyasnandurkar.TicketingSystem.repository;

import com.shreyasnandurkar.TicketingSystem.entity.Comment;
import com.shreyasnandurkar.TicketingSystem.entity.Ticket;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface CommentRepository extends JpaRepository<Comment, UUID> {

    List<Comment> findByTicket(Ticket ticket);
}
