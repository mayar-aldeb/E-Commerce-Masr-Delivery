package org.route.model.orderPromotion;

import jakarta.persistence.Entity;
import lombok.NoArgsConstructor;
import org.route.model.Customer;
import org.route.model.Order;
import org.route.model.OrderInvoice;
import org.route.model.orderPromotion.promotionCondition.PromotionCondition;

import java.math.BigDecimal;
import java.util.List;
@Entity
@NoArgsConstructor
public class FreeDeliveryPromotion extends Promotion {

    @Override
    public boolean applyPromotion(OrderInvoice invoice, Customer customer, Order order) {
        checkConditions(invoice,customer,order);
        invoice.setDeliveryFee(BigDecimal.valueOf(0));
        return true;
    }


}
