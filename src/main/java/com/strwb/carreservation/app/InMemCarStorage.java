package com.strwb.carreservation.app;

import static java.util.function.Predicate.not;
import static lombok.AccessLevel.PRIVATE;

import com.strwb.carreservation.app.model.Car;
import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Predicate;

@Component
@FieldDefaults(makeFinal = true, level = PRIVATE)
public class InMemCarStorage implements CarStorage {

    ConcurrentHashMap<UUID, Car> storage;

    public InMemCarStorage() {
        this.storage = new ConcurrentHashMap<>();
    }

    @Override
    public void save(Car car) {
        storage.put(car.id(), car);
    }

    @Override
    public Optional<Car> getCar(UUID carId) {
        return Optional.ofNullable(storage.get(carId));
    }

    @Override
    public List<Car> getAllCars() {
        return storage.values()
                .stream()
                .toList();
    }

    @Override
    public List<Car> getCarsByType(Car.CarType carType) {
        return storage.values().stream()
                .filter(car -> car.carType() == carType)
                .toList();
    }
}
