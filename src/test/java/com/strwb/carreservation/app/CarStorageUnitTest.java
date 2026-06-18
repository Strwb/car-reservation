package com.strwb.carreservation.app;

import com.strwb.carreservation.app.model.Car;
import com.strwb.carreservation.app.model.Car.CarType;
import org.junit.jupiter.api.Test;

import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

class CarStorageUnitTest {

    CarStorage sut = new InMemCarStorage();

    @Test
    void shouldSaveCar() {
        // given
        var car = new Car(UUID.randomUUID(), CarType.SEDAN);
        // when
        sut.save(car);
        // then
        assertThat(sut.getCar(car.id())).contains(car);
    }

    @Test
    void shouldReturnAllSavedCards() {
        // given
        var sedan = new Car(UUID.randomUUID(), CarType.SEDAN);
        var suv = new Car(UUID.randomUUID(), CarType.SUV);
        // when
        sut.save(sedan);
        sut.save(suv);
        // then
        assertThat(sut.getAllCars()).containsExactlyInAnyOrder(sedan, suv);
    }

    @Test
    void shouldReturnCarsByType() {
        // given
        var sedan = new Car(UUID.randomUUID(), CarType.SEDAN);
        var suv = new Car(UUID.randomUUID(), CarType.SUV);
        // when
        sut.save(sedan);
        sut.save(suv);
        // then
        assertThat(sut.getCarsByType(CarType.SEDAN)).containsExactly(sedan);
    }

    @Test
    void shouldReturnNotReturnUnknownCars() {
        assertThat(sut.getCar(UUID.randomUUID())).isEmpty();
    }
}
