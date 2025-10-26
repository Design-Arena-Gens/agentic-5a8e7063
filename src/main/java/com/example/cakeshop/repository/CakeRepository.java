package com.example.cakeshop.repository;

import com.example.cakeshop.model.Cake;
import java.math.BigDecimal;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface CakeRepository extends JpaRepository<Cake, Long>, JpaSpecificationExecutor<Cake> {
    List<Cake> findByFeaturedTrue();
    long countByAvailableTrue();
    long countByFeaturedTrue();
    List<Cake> findByFlavorContainingIgnoreCase(String flavor);
    List<Cake> findByPriceBetween(BigDecimal min, BigDecimal max);
}
