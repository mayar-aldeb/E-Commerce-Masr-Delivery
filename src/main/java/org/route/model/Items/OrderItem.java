package org.route.model.Items;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.route.model.Order;


@Setter
@Getter
@Entity
@NoArgsConstructor
public class OrderItem {
    @EmbeddedId
    private OrderItemId id;
    @ManyToOne
    @MapsId("itemId")
    private MenuItem item;
    @ManyToOne
    @MapsId("orderId")
    private Order order;
    private int quantity;

    public OrderItem(int quantity, MenuItem item) {
        this.quantity = quantity;
        this.item=item;
    }



}
