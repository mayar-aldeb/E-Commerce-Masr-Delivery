package org.route.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.route.model.orderPromotion.Promotion;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Getter
@Setter
@Entity
@NoArgsConstructor
public class OrderInvoice {
    @Id
    private Integer id;
    @OneToOne
    @MapsId
    private Order order;
    private BigDecimal subTotal;
    private BigDecimal deliveryFee;
    private BigDecimal serviceFee;
    private LocalDateTime orderDate;
    private boolean payed;
    @ManyToOne
    private Promotion promotion;


    public OrderInvoice( Order order) {
        this.order=order;
        this.orderDate=order.getPlacedAt();
        promotion=null;
        payed=false;
    }


}
