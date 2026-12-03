package org.route.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.route.model.Items.MenuItem;

import java.util.*;


@Getter
@Setter
@NoArgsConstructor
@Entity
public class Restaurant  {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;
    @NotBlank
    private String name;
    @NotBlank(message = "you have to inter district.")
    @OneToOne
    private Address address;
    private double rate;
    private boolean open;
    private int completedOrders;
    @OneToMany(mappedBy = "restaurant")
    private List<MenuItem> items=new ArrayList<>();

    public Restaurant(String name, Address address, double rate) {
        this.name = name;
        this.address = address;
        this.rate = rate;
        this.open = true;

    }

    public void setItem(MenuItem item) {
        this.items.add(item);
    }



}
