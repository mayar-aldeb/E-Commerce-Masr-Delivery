package org.route.repository;

import org.route.model.orderPromotion.promotionCondition.PromotionCondition;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PromotionConditionRepo extends JpaRepository<PromotionCondition,Integer> {
}
