package com.ecommerce.inventoryservice.repository;

import com.ecommerce.inventoryservice.entity.MovementType;
import com.ecommerce.inventoryservice.entity.StockMovement;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface StockMovementRepository extends JpaRepository<StockMovement, Long> {

    List<StockMovement> findByProductId(Long productId);

    List<StockMovement> findByMovementType(MovementType movementType);

    List<StockMovement> findByProductIdOrderByCreatedAtDesc(Long productId);
}
