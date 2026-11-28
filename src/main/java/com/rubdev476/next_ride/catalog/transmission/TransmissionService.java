package com.rubdev476.next_ride.catalog.transmission;

import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional(readOnly = true)
public class TransmissionService {

    private final TransmissionRepository transmissionRepository;

    public TransmissionService(TransmissionRepository transmissionRepository) {
        this.transmissionRepository = transmissionRepository;
    }

    public List<TransmissionDTO> getAllTransmissions() {
        return transmissionRepository.findAll(Sort.by("transmissionId"))
                .stream()
                .map(TransmissionDTO::from)
                .toList();
    }

    public List<String> getTransmissionsInUse() {
        return transmissionRepository.getTransmissionsInUse();
    }
}
