package com.shreyasnandurkar.TicketingSystem.specification;

import com.shreyasnandurkar.TicketingSystem.entity.Ticket;
import com.shreyasnandurkar.TicketingSystem.entity.TicketStatus;
import jakarta.persistence.criteria.Predicate;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.util.StringUtils;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
public class TicketSpecification {

    public static Specification<Ticket> getTicketsByFilters(String status, String priority, String keyword,
                                                            UUID userId){
        return (root, query, criteriaBuilder) -> {
            List<Predicate> predicates = new ArrayList<>();

            //Filter by Status
            if (StringUtils.hasText(status)) {
                predicates.add(criteriaBuilder.equal(root.get("status"), TicketStatus.valueOf(status.toUpperCase())));
            }

            //Filter by Priority
            if (StringUtils.hasText(priority)) {
                predicates.add(criteriaBuilder.equal(root.get("priority"), priority));
            }

            //Filter by Keyword (title or description partial match)
            if (StringUtils.hasText(keyword)) {
                String searchPattern = "%" + keyword.toLowerCase() + "%";
                Predicate titleMatch = criteriaBuilder.like(criteriaBuilder.lower(root.get("title")), searchPattern);
                Predicate descMatch = criteriaBuilder.like(criteriaBuilder.lower(root.get("description")), searchPattern);

                predicates.add(criteriaBuilder.or(titleMatch, descMatch));
            }

            //Filter by userId
            if (userId != null) {
                predicates.add(criteriaBuilder.equal(root.get("user").get("id"), userId));
            }

            return criteriaBuilder.and(predicates.toArray(new Predicate[0]));
        };
    }
}
