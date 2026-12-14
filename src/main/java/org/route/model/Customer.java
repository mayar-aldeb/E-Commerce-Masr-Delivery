package org.route.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Positive;
import org.route.enums.CustomerLoyaltyTier;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Getter
@Setter
@Entity
public class Customer extends User {
    private String phone;
    @OneToMany(cascade = CascadeType.ALL)
    private List<Address> addresses=new ArrayList<>();
    private BigDecimal balance;
    private int completedOrders;
    @Enumerated(EnumType.STRING)
    private CustomerLoyaltyTier loyaltyTier;
    private LocalDateTime lastOrder;


    public Customer() {
        this.lastOrder=null;
        this.loyaltyTier=CustomerLoyaltyTier.BRONZE;
    }



}
