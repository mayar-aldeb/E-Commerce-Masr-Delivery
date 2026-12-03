package org.route.model.orderPromotion;

import jakarta.persistence.Entity;
import lombok.NoArgsConstructor;
import org.route.model.Customer;
import org.route.model.Order;
import org.route.model.OrderInvoice;
import org.route.model.orderPromotion.promotionCondition.PromotionCondition;
import org.springframework.data.repository.cdi.Eager;

import java.math.BigDecimal;
import java.util.List;
@Entity
@NoArgsConstructor
public class FixedAmountDiscountPromotion extends Promotion {
    private BigDecimal amount;

    @Override
    public boolean applyPromotion(OrderInvoice invoice, Customer customer, Order order) {
        checkConditions(invoice, customer, order);
        if(invoice.getSubTotal().compareTo(amount)<0)
            return false;
        invoice.setSubTotal(invoice.getSubTotal().subtract(amount));
        return true;
    }
}
