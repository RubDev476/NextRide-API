package com.rubdev476.next_ride.catalog;

import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional(readOnly = true)
public class BrandService {

    private final BrandRepository brandRepository;

    public BrandService(BrandRepository brandRepository) {
        this.brandRepository = brandRepository;
    }

    public List<BrandDTO> getAllBrands() {
        return brandRepository.findAll(Sort.by("brandId"))
                .stream()
                .map(BrandDTO::from)
                .toList();
    }

    public List<String> getBrandsInUse() {
        return brandRepository.getBrandsInUse();
    }
}
