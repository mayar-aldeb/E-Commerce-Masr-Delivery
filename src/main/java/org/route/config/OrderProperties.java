package org.route.config;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;

import java.math.BigDecimal;

@Getter
@Setter
@ConfigurationProperties(prefix = "order")
public class OrderProperties {
    private BigDecimal discountRate;
    private Integer deliveryFree;
    private BigDecimal deliveryBase;
    private BigDecimal deliveryFeePerKm;
    private BigDecimal serviceRate;
}
