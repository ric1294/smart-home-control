package com.smarthome.appliance;

import com.smarthome.model.ThermostatMode;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

@DisplayName("AirConditioner")
class AirConditionerTest {

    private AirConditioner ac;

    @BeforeEach
    void setUp() {
        ac = new AirConditioner("ac-test", "Test AC");
    }

    @Test
    @DisplayName("starts with thermostat in OFF mode")
    void startsOff() {
        assertThat(ac.isOn()).isFalse();
        assertThat(ac.getThermostatMode()).isEqualTo(ThermostatMode.OFF);
    }

    @Test
    @DisplayName("turnOn() sets thermostat to ON mode")
    void turnOnSetsThermostat() {
        ac.turnOn();
        assertThat(ac.isOn()).isTrue();
        assertThat(ac.getThermostatMode()).isEqualTo(ThermostatMode.ON);
    }

    @Test
    @DisplayName("turnOff() sets thermostat to OFF mode")
    void turnOffSetsThermostat() {
        ac.turnOn();
        ac.turnOff();
        assertThat(ac.isOn()).isFalse();
        assertThat(ac.getThermostatMode()).isEqualTo(ThermostatMode.OFF);
    }

    @Test
    @DisplayName("turnOn() twice is idempotent")
    void turnOnIdempotent() {
        ac.turnOn();
        ac.turnOn();
        assertThat(ac.isOn()).isTrue();
    }

    @Test
    @DisplayName("turnOff() when already off is a no-op")
    void turnOffWhenAlreadyOff() {
        ac.turnOff();
        assertThat(ac.isOn()).isFalse();
    }

    @Test
    @DisplayName("getStatus() reflects thermostat mode")
    void statusContainsMode() {
        ac.turnOn();
        var status = ac.getStatus();
        assertThat(status.getType()).isEqualTo("AIR_CONDITIONER");
        assertThat(status.isOn()).isTrue();
        assertThat(status.getDetails()).containsEntry("thermostatMode", "ON");
    }
}
