package stationery.orderms;

import org.bson.Document;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.data.domain.*;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.aggregation.Aggregation;
import org.springframework.data.mongodb.core.aggregation.AggregationResults;
import stationery.orderms.controller.dto.OrderResponse;
import stationery.orderms.entity.OrderEntity;
import stationery.orderms.listener.dto.OrderCreatedEvent;
import stationery.orderms.listener.dto.OrderItemEvent;
import stationery.orderms.repository.OrderRepository;
import stationery.orderms.service.OrderService;

import java.math.BigDecimal;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.*;

class OrderServiceTest {

    private OrderRepository orderRepository;
    private MongoTemplate mongoTemplate;
    private OrderService orderService;

    @BeforeEach
    void setUp() {
        orderRepository = mock(OrderRepository.class);
        mongoTemplate = mock(MongoTemplate.class);
        orderService = new OrderService(orderRepository, mongoTemplate);
    }

    @Test
    void save_shouldPersistOrderEntity() {

        var event = new OrderCreatedEvent(
                1L,
                100L,
                List.of(new OrderItemEvent("Caneta", 2, new BigDecimal("5.00")))
        );

        orderService.save(event);

        ArgumentCaptor<OrderEntity> captor = ArgumentCaptor.forClass(OrderEntity.class);
        verify(orderRepository).save(captor.capture());

        var saved = captor.getValue();
        assertThat(saved.getOrderId()).isEqualTo(1L);
        assertThat(saved.getCustomerId()).isEqualTo(100L);
        assertThat(saved.getItems()).hasSize(1);
        assertThat(saved.getTotal()).isEqualByComparingTo("10.00");
    }

    @Test
    void findAllByCustomerId_shouldReturnMappedPage() {

        var entity = new OrderEntity();
        entity.setOrderId(1L);
        entity.setCustomerId(100L);
        entity.setTotal(new BigDecimal("20.00"));

        var pageRequest = PageRequest.of(0, 10);
        var entities = new PageImpl<>(List.of(entity), pageRequest, 1);

        when(orderRepository.findAllByCustomerId(100L, pageRequest)).thenReturn(entities);

        Page<OrderResponse> result = orderService.findAllByCustomerId(100L, pageRequest);

        assertThat(result.getContent()).hasSize(1);
        var response = result.getContent().get(0);
        assertThat(response.orderId()).isEqualTo(1L);
        assertThat(response.customerId()).isEqualTo(100L);
        assertThat(response.total()).isEqualByComparingTo("20.00");
    }

    @Test
    void findTotalOnOrdersByCustomerId_shouldReturnSum() {

        AggregationResults<Document> aggResult = mock(AggregationResults.class);

        when(aggResult.getUniqueMappedResult())
                .thenReturn(new Document("total", new BigDecimal("45.50")));

        when(mongoTemplate.aggregate(any(Aggregation.class), eq("tb_orders"), eq(Document.class)))
                .thenReturn(aggResult);

        BigDecimal total = orderService.findTotalOnOrdersByCustomerId(200L);

        assertThat(total).isEqualByComparingTo("45.50");
    }

}
