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
public class SubtotalDiscountPromotion extends Promotion {

    private BigDecimal discountRate;
    private BigDecimal maximumDiscountCap;


    @Override
    public boolean applyPromotion(OrderInvoice invoice, Customer customer, Order order) {
        checkConditions(invoice,customer,order);
        BigDecimal discount=invoice.getSubTotal().multiply(discountRate);
        if(discount.compareTo(maximumDiscountCap)>0)
            discount=maximumDiscountCap;
        invoice.setSubTotal(invoice.getSubTotal().subtract(discount));
        return true;
    }



}
