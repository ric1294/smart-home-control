package com.smarthome.service;

import com.smarthome.appliance.AirConditioner;
import com.smarthome.appliance.Appliance;
import com.smarthome.appliance.Fan;
import com.smarthome.appliance.Light;
import com.smarthome.exception.ApplianceNotFoundException;
import com.smarthome.exception.InvalidFanSpeedException;
import com.smarthome.model.ApplianceStatus;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@DisplayName("SmartHomeService")
class SmartHomeServiceTest {

    private SmartHomeService service;
    private Light  light;
    private Fan    fan;
    private AirConditioner ac;

    @BeforeEach
    void setUp() {
        light = new Light("light-1", "Living Room Light");
        fan   = new Fan("fan-1",    "Ceiling Fan");
        ac    = new AirConditioner("ac-1", "Main AC");

        List<Appliance> appliances = List.of(light, fan, ac);
        service = new SmartHomeService(appliances);
    }

    // -------------------------------------------------------------------------
    // getAllStatuses
    // -------------------------------------------------------------------------

    @Test
    @DisplayName("getAllStatuses() returns a status for each registered appliance")
    void getAllStatusesReturnsAll() {
        List<ApplianceStatus> statuses = service.getAllStatuses();
        assertThat(statuses).hasSize(3);
        assertThat(statuses).extracting(ApplianceStatus::getId)
                .containsExactlyInAnyOrder("light-1", "fan-1", "ac-1");
    }

    // -------------------------------------------------------------------------
    // getStatus
    // -------------------------------------------------------------------------

    @Test
    @DisplayName("getStatus() returns correct status for known appliance")
    void getStatusKnownAppliance() {
        ApplianceStatus status = service.getStatus("light-1");
        assertThat(status.getId()).isEqualTo("light-1");
        assertThat(status.isOn()).isFalse();
    }

    @Test
    @DisplayName("getStatus() throws ApplianceNotFoundException for unknown id")
    void getStatusUnknown() {
        assertThatThrownBy(() -> service.getStatus("unknown-id"))
                .isInstanceOf(ApplianceNotFoundException.class);
    }

    // -------------------------------------------------------------------------
    // turnOn / turnOff
    // -------------------------------------------------------------------------

    @Test
    @DisplayName("turnOn() activates the appliance and returns new status")
    void turnOnActivates() {
        ApplianceStatus status = service.turnOn("light-1");
        assertThat(status.isOn()).isTrue();
        assertThat(light.isOn()).isTrue();
    }

    @Test
    @DisplayName("turnOff() deactivates the appliance and returns new status")
    void turnOffDeactivates() {
        service.turnOn("ac-1");
        ApplianceStatus status = service.turnOff("ac-1");
        assertThat(status.isOn()).isFalse();
        assertThat(ac.isOn()).isFalse();
    }

    @Test
    @DisplayName("turnOn() on unknown id throws ApplianceNotFoundException")
    void turnOnUnknown() {
        assertThatThrownBy(() -> service.turnOn("no-such-device"))
                .isInstanceOf(ApplianceNotFoundException.class);
    }

    // -------------------------------------------------------------------------
    // setFanSpeed
    // -------------------------------------------------------------------------

    @Test
    @DisplayName("setFanSpeed() sets the fan to the requested speed")
    void setFanSpeedValid() {
        ApplianceStatus status = service.setFanSpeed("fan-1", 2);
        assertThat(status.isOn()).isTrue();
        assertThat(fan.getSpeed()).isEqualTo(2);
    }

    @Test
    @DisplayName("setFanSpeed() with 0 turns fan off")
    void setFanSpeedZero() {
        service.setFanSpeed("fan-1", 2);
        service.setFanSpeed("fan-1", 0);
        assertThat(fan.isOn()).isFalse();
    }

    @Test
    @DisplayName("setFanSpeed() on a non-Fan appliance throws IllegalArgumentException")
    void setFanSpeedOnNonFan() {
        assertThatThrownBy(() -> service.setFanSpeed("light-1", 1))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    @DisplayName("setFanSpeed() with out-of-range value throws InvalidFanSpeedException")
    void setFanSpeedOutOfRange() {
        assertThatThrownBy(() -> service.setFanSpeed("fan-1", 3))
                .isInstanceOf(InvalidFanSpeedException.class);
    }

    // -------------------------------------------------------------------------
    // turnOffAll (system update)
    // -------------------------------------------------------------------------

    @Test
    @DisplayName("turnOffAll() powers down every registered appliance")
    void turnOffAllPowersDownEverything() {
        service.turnOn("light-1");
        service.setFanSpeed("fan-1", 2);
        service.turnOn("ac-1");

        service.turnOffAll();

        assertThat(light.isOn()).isFalse();
        assertThat(fan.isOn()).isFalse();
        assertThat(ac.isOn()).isFalse();
    }

    @Test
    @DisplayName("turnOffAll() is safe when all appliances are already off")
    void turnOffAllWhenAllAlreadyOff() {
        // should not throw
        service.turnOffAll();
        assertThat(service.getAllStatuses()).allMatch(s -> !s.isOn());
    }
}
