package com.example.cakeshop.service.impl;

import com.example.cakeshop.dto.CakeFilter;
import com.example.cakeshop.model.Cake;
import com.example.cakeshop.repository.CakeRepository;
import com.example.cakeshop.service.CakeService;
import com.example.cakeshop.service.StorageService;
import jakarta.persistence.criteria.Predicate;
import java.io.IOException;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

@Service
@Transactional
public class CakeServiceImpl implements CakeService {

    private final CakeRepository cakeRepository;
    private final StorageService storageService;

    public CakeServiceImpl(CakeRepository cakeRepository, StorageService storageService) {
        this.cakeRepository = cakeRepository;
        this.storageService = storageService;
    }

    @Override
    public Page<Cake> getCakes(CakeFilter filter, Pageable pageable) {
        Specification<Cake> specification = buildSpecification(filter);
        return cakeRepository.findAll(specification, pageable);
    }

    @Override
    public List<Cake> getFeaturedCakes() {
        return cakeRepository.findByFeaturedTrue();
    }

    @Override
    public Optional<Cake> findById(Long id) {
        return cakeRepository.findById(id);
    }

    @Override
    public Cake saveCake(Cake cake, MultipartFile image) {
        if (image != null && !image.isEmpty()) {
            try {
                String path = storageService.storeCakeImage(image);
                cake.setImagePath(path);
            } catch (IOException e) {
                throw new RuntimeException("Failed to store cake image", e);
            }
        }
        return cakeRepository.save(cake);
    }

    @Override
    public void deleteCake(Long id) {
        cakeRepository.deleteById(id);
    }

    private Specification<Cake> buildSpecification(CakeFilter filter) {
        return (root, query, builder) -> {
            List<Predicate> predicates = new ArrayList<>();

            if (filter != null) {
                if (filter.getQuery() != null && !filter.getQuery().isBlank()) {
                    String like = "%" + filter.getQuery().toLowerCase() + "%";
                    predicates.add(builder.or(
                        builder.like(builder.lower(root.get("name")), like),
                        builder.like(builder.lower(root.get("description")), like)
                    ));
                }
                if (filter.getFlavor() != null && !filter.getFlavor().isBlank()) {
                    predicates.add(builder.like(builder.lower(root.get("flavor")), "%" + filter.getFlavor().toLowerCase() + "%"));
                }
                if (filter.getOccasion() != null && !filter.getOccasion().isBlank()) {
                    predicates.add(builder.like(builder.lower(root.get("occasion")), "%" + filter.getOccasion().toLowerCase() + "%"));
                }
                if (filter.getMinPrice() != null) {
                    predicates.add(builder.greaterThanOrEqualTo(root.get("price"), filter.getMinPrice()));
                }
                if (filter.getMaxPrice() != null) {
                    predicates.add(builder.lessThanOrEqualTo(root.get("price"), filter.getMaxPrice()));
                }
            }

            return builder.and(predicates.toArray(new Predicate[0]));
        };
    }
}
