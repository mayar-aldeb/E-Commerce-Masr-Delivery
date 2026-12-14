package org.route.service;

import lombok.RequiredArgsConstructor;
import org.route.exception.OrderException;
import org.route.model.orderPromotion.Promotion;
import org.route.repository.PromotionConditionRepo;
import org.route.repository.PromotionRepo;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class PromotionService {
    private final PromotionRepo promotionRepo;
    private final PromotionConditionRepo promotionConditionRepo;

    public Promotion getPromotion(String promotionCode) {
        return promotionRepo.findById(promotionCode.toLowerCase()).orElseThrow(()->new OrderException(HttpStatus.NOT_FOUND,"invalid promotion code"));
    }

    public void savePromotion(Promotion promotion) {
        promotionConditionRepo.saveAll(promotion.getCondition());
        promotionRepo.save(promotion);
    }

    public List<Promotion> findAllPromotions(){
        return promotionRepo.findAll();
    }
}
