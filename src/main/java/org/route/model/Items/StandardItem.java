package org.route.model.Items;

import jakarta.persistence.Entity;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
@NoArgsConstructor
@Entity
public class StandardItem extends MenuItem {

    @Override
    public BigDecimal calculatePrice() {
        return getPrice();
    }
}
