package org.route.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

@Embeddable
@Getter
@Setter
public class Coordinates {
    Double lon;
    Double lat;
    public Coordinates() {
    }
    public Coordinates(Double lon, Double lat) {
        this.lon = lon;
        this.lat = lat;
    }

}
