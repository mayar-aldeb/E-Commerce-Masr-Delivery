package org.route.model;

import jakarta.persistence.*;
import lombok.NoArgsConstructor;
import org.route.enums.VehicleType;
import lombok.Getter;
import lombok.Setter;

import java.util.LinkedList;
import java.util.List;

@Getter
@Setter
@Entity
@NoArgsConstructor
public class Rider {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;
    private String name;
    private VehicleType vehicleType;
    private String district;
    private boolean available;
    private int completedOrders;
    @OneToOne
    private Order activeOrder;
    @OneToMany(mappedBy = "rider")
    private final List<Order> completedDeliveries=new LinkedList<>();


    public Rider(String name, VehicleType vehicleType) {
        this.name = name;
        this.vehicleType = vehicleType;
    }



}
