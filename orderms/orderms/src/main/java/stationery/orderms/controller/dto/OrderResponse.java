package stationery.orderms.controller.dto;

import stationery.orderms.entity.OrderEntity;
import stationery.orderms.entity.OrderItem;

import java.math.BigDecimal;
import java.util.List;

public record OrderResponse(Long orderId,
                            Long customerId,
                            BigDecimal total,
                            List<OrderItem> items) {

    public static OrderResponse fromEntity(OrderEntity entity){
        return new OrderResponse(
                entity.getOrderId(),
                entity.getCustomerId(),
                entity.getTotal(),
                entity.getItems()
        );
    }
}
