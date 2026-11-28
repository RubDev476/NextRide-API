package com.rubdev476.next_ride.catalog;

import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional(readOnly = true)
public class ColorService {

    private final ColorRepository colorRepository;

    public ColorService(ColorRepository colorRepository) {
        this.colorRepository = colorRepository;
    }

    public List<ColorDTO> getAllColors() {
        return colorRepository.findAll(Sort.by("colorId"))
                .stream()
                .map(ColorDTO::from)
                .toList();
    }

    public List<String> getColorsInUse() {
        return colorRepository.getColorsInUse();
    }
}
