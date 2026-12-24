package order.service.com.repository;

import order.service.com.enums.OutboxStatusEnums;
import order.service.com.outbox.OutboxEvent;
import order.service.com.outbox.OutboxStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface OutboxRepository extends JpaRepository<OutboxEvent, UUID> {

        List<OutboxEvent> findTop100ByStatusOrderByCreatedAtAsc(
                OutboxStatusEnums status
    );
}
