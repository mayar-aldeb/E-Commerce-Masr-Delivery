package org.route.model;

import jakarta.persistence.*;
import lombok.*;
import org.route.enums.OrderStatus;
import org.route.model.Items.OrderItem;
import org.route.model.orderStatus.OrderState;
import org.route.model.orderStatus.PlacedState;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Builder
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "orders")
public class Order {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;
    @ManyToOne
    private Customer customer;
    @ManyToOne
    private Restaurant restaurant;
    @OneToOne
    private Address deliveryAddress;
    @Builder.Default
    @OneToMany(mappedBy = "order")
    private List<OrderItem> items=new ArrayList<>();
    @OneToOne(mappedBy = "order")
    private OrderInvoice invoice;
    @ManyToOne
    private Rider rider;
    @Builder.Default
    private LocalDateTime placedAt =LocalDateTime.now();
    @Enumerated(EnumType.STRING)
    private OrderStatus orderStatus;
    private BigDecimal totalPrice;
    @Builder.Default
    @Transient
    private OrderState state=new PlacedState();
    private int orderPriority;

    @PostLoad
    private void initializeState() {
        this.state = OrderStateFactory.getState(orderStatus);
    }

}
