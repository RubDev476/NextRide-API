package com.rubdev476.next_ride.car;

import com.rubdev476.next_ride.common.exception.ResourceNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional(readOnly = true)
public class CarService {

    private final CarRepository carRepository;

    public CarService(CarRepository carRepository) {
        this.carRepository = carRepository;
    }

    public List<CarDTO> getAllCars() {
        return carRepository.getAllCars();
    }

    public CarDTO getCarById(Integer id) {
        return carRepository.findCarDtoById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Car with id " + id + " not found"));
    }

    public List<Integer> getYearsInUse() {
        return carRepository.getYearsInUse();
    }

    public List<Integer> getDoorsInUse() {
        return carRepository.getDoorsInUse();
    }
}
