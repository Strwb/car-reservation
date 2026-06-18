package com.strwb.carreservation.app;

import com.strwb.carreservation.app.model.Car;
import com.strwb.carreservation.app.model.Car.CarType;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface CarStorage {

    void save(Car car);

    Optional<Car> getCar(UUID carId);

    List<Car> getAllCars();

    List<Car> getCarsByType(CarType carType);
}
