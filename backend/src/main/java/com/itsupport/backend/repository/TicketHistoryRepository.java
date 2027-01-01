package com.itsupport.backend.repository;




import com.itsupport.backend.entity.TicketHistory;
import com.itsupport.backend.entity.enums.HistoryAction;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface TicketHistoryRepository
        extends JpaRepository<TicketHistory, Long> {

    List<TicketHistory> findByTicket_IdOrderByCreatedAtDesc(
            Long ticketId
    );

    Page<TicketHistory> findByTicket_Id(
            Long ticketId,
            Pageable pageable
    );

    Page<TicketHistory> findByTicket_IdAndTicket_User_Id(
            Long ticketId,
            Long userId,
            Pageable pageable
    );

    Page<TicketHistory> findByPerformedBy_Id(
            Long userId,
            Pageable pageable
    );

    List<TicketHistory> findByTicket_IdAndActionOrderByCreatedAtDesc(
            Long ticketId,
            HistoryAction action
    );

    List<TicketHistory> findByTicket_IdAndSystemGeneratedTrueOrderByCreatedAtDesc(
            Long ticketId
    );
    
    long countByTicket_Id(Long ticketId);
}
