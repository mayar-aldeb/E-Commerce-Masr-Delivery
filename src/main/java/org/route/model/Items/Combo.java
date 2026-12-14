package org.route.model.Items;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Entity;
import jakarta.persistence.ManyToMany;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.route.config.OrderProperties;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Getter
@NoArgsConstructor
@Entity
public class Combo extends MenuItem{
    @ManyToMany
    private final List<MenuItem> comboItems= new ArrayList<>();

    @Override
    public BigDecimal calculatePrice() {
        BigDecimal discount=getPrice().multiply(new OrderProperties().getDiscountRate());
        return getPrice().subtract(discount);
    }

}
