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
public class Restaurant extends User {
    @OneToOne(cascade = CascadeType.ALL)
    private Address address;
    private double rate;
    private boolean open;
    private int completedOrders;
    @OneToMany(mappedBy = "restaurant")
    private List<MenuItem> items=new ArrayList<>();

    public void setItem(MenuItem item) {
        this.items.add(item);
    }



}
