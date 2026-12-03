package org.route.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Positive;
import lombok.NoArgsConstructor;
import org.route.enums.CustomerLoyaltyTier;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@Entity
public class Customer {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;
    @NotBlank
    private String name;
    @Pattern(regexp = "01[0125]\\d{8}",message = "invalid phone number.")
    private String phone;
    @OneToMany
    private List<Address> addresses=new ArrayList<>();
    @Positive
    private BigDecimal balance;
    private int completedOrders;
    private CustomerLoyaltyTier loyaltyTier;
    private LocalDateTime lastOrder;


    public Customer(String name, String phone,Address address, BigDecimal balance) {
        this.name = name;
        this.phone = phone;
        this.addresses.add(address);
        this.lastOrder=null;
        this.balance = balance;
        this.loyaltyTier=CustomerLoyaltyTier.BRONZE;
    }



}
