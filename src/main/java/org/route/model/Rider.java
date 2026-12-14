package org.route.model;

import jakarta.persistence.*;
import lombok.EqualsAndHashCode;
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
public class Rider extends User {

    @Enumerated(EnumType.STRING)
    private VehicleType vehicleType;
    private String district;
    private boolean available;
    private int completedOrders;
    @OneToOne
    private Order activeOrder;
    @OneToMany(mappedBy = "rider")
    private final List<Order> completedDeliveries=new LinkedList<>();


}
