package order.service.com.event;

import java.math.BigDecimal;
import java.time.Instant;

public record OrderCreatedEvent (String eventId,
                                 Long orderId,
                                 String customerId,
                                 String productId,
                                 Integer quantity,
                                 BigDecimal totalAmount,
                                 Instant occurredAt
) {
        }