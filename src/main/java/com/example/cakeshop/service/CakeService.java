package com.example.cakeshop.service;

import com.example.cakeshop.dto.CakeFilter;
import com.example.cakeshop.model.Cake;
import java.util.List;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.web.multipart.MultipartFile;

public interface CakeService {
    Page<Cake> getCakes(CakeFilter filter, Pageable pageable);
    List<Cake> getFeaturedCakes();
    Optional<Cake> findById(Long id);
    Cake saveCake(Cake cake, MultipartFile image);
    void deleteCake(Long id);
}
