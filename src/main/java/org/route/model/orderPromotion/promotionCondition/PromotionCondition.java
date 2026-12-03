package org.route.model.orderPromotion.promotionCondition;

import com.fasterxml.jackson.annotation.JsonSubTypes;
import com.fasterxml.jackson.annotation.JsonTypeInfo;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import org.route.exception.PromotionException;
import org.route.model.Customer;
import org.route.model.Order;
import org.route.model.OrderInvoice;
import org.route.model.orderPromotion.Promotion;


@JsonTypeInfo(
        use = JsonTypeInfo.Id.NAME,
        property = "conditionType"
)
@JsonSubTypes({
        @JsonSubTypes.Type(value = DistrictCondition.class, name = "DistrictCondition"),
        @JsonSubTypes.Type(value = ExpiryDateCondition.class, name = "ExpiryDateCondition"),
        @JsonSubTypes.Type(value = FirstTimeCustomerCondition.class, name = "FirstTimeCustomerCondition"),
        @JsonSubTypes.Type(value = MinimumSubTotalCondition.class, name = "MinimumSubTotalCondition")
})
@Getter
@Setter
@Entity
@Inheritance(strategy = InheritanceType.JOINED)
public abstract class PromotionCondition {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;
    @ManyToOne
    private Promotion promotion;

    public abstract void checkCondition(OrderInvoice invoice, Customer customer, Order order) throws PromotionException;
}
