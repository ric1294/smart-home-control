package com.smarthome.appliance;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@DisplayName("Fan")
class FanTest {

    private Fan fan;

    @BeforeEach
    void setUp() {
        fan = new Fan("fan-test", "Test Fan");
    }

    @Test
    @DisplayName("starts at speed 0 (off)")
    void startsAtZero() {
        assertThat(fan.getSpeed()).isZero();
        assertThat(fan.isOn()).isFalse();
    }

    @Test
    @DisplayName("turnOn() sets speed to 1 when off")
    void turnOnSetsSpeedToOne() {
        fan.turnOn();
        assertThat(fan.getSpeed()).isEqualTo(1);
        assertThat(fan.isOn()).isTrue();
    }

    @Test
    @DisplayName("turnOn() is a no-op when fan is already running")
    void turnOnWhenRunningIsNoOp() {
        fan.setSpeed(2);
        fan.turnOn();
        assertThat(fan.getSpeed()).isEqualTo(2); // speed unchanged
    }

    @Test
    @DisplayName("turnOff() reduces speed to 0")
    void turnOffReducesSpeedToZero() {
        fan.turnOn();
        fan.turnOff();
        assertThat(fan.getSpeed()).isZero();
        assertThat(fan.isOn()).isFalse();
    }

    @Test
    @DisplayName("turnOff() when already off is a no-op")
    void turnOffWhenAlreadyOff() {
        fan.turnOff();
        assertThat(fan.getSpeed()).isZero();
    }

    @ParameterizedTest(name = "setSpeed({0}) is valid")
    @ValueSource(ints = {0, 1, 2})
    @DisplayName("setSpeed() accepts valid speeds 0, 1, 2")
    void validSpeeds(int speed) {
        fan.setSpeed(speed);
        assertThat(fan.getSpeed()).isEqualTo(speed);
    }

    @ParameterizedTest(name = "setSpeed({0}) throws")
    @ValueSource(ints = {-1, 3, 100})
    @DisplayName("setSpeed() rejects out-of-range values")
    void invalidSpeeds(int speed) {
        assertThatThrownBy(() -> fan.setSpeed(speed))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    @DisplayName("getStatus() reflects current speed")
    void statusContainsSpeed() {
        fan.setSpeed(2);
        var status = fan.getStatus();
        assertThat(status.getType()).isEqualTo("FAN");
        assertThat(status.isOn()).isTrue();
        assertThat(status.getDetails()).containsEntry("speed", 2);
    }
}
