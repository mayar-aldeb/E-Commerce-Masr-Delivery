package org.route.service;

import lombok.RequiredArgsConstructor;
import org.route.dto.rider.RiderRequest;
import org.route.dto.rider.RiderResponse;
import org.route.exception.RiderException;
import org.route.mapper.RiderMapper;
import org.route.model.Order;
import org.route.model.Rider;
import org.route.repository.RiderRepo;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import java.util.List;


@Service
@RequiredArgsConstructor
public class RiderService {
    private final RiderRepo riderRepo;
    private final RiderMapper riderMapper;

    public void addRider(RiderRequest riderRequest){
        Rider rider=riderMapper.toEntity(riderRequest);
        rider.setAvailable(true);
        riderRepo.save(rider);
    }


    public List<RiderResponse> displayRiders(){
        return riderRepo.findAll().stream().map(riderMapper::toResponse).toList();
    }

    public Rider findRiderById(int riderId){
        return riderRepo.findById(riderId).orElseThrow(()->new RiderException(HttpStatus.NOT_FOUND,"Rider not found"));
    }

    public void assignOrderToRider(Rider rider,Order order){
        rider.setDistrict(order.getDeliveryAddress().getDistrict());
        rider.setActiveOrder(order);
    }

    public void deliverOrder(Rider rider,Order order){
        rider.setDistrict(null);
        rider.setCompletedOrders(rider.getCompletedOrders()+1);
        rider.setActiveOrder(null);
        rider.getCompletedDeliveries().addFirst(order);
    }

}
