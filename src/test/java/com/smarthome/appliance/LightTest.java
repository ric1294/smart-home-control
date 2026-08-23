package com.smarthome.appliance;

import com.smarthome.model.SwitchPosition;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

@DisplayName("Light")
class LightTest {

    private Light light;

    @BeforeEach
    void setUp() {
        light = new Light("light-test", "Test Light");
    }

    @Test
    @DisplayName("starts in OFF state")
    void startsOff() {
        assertThat(light.isOn()).isFalse();
        assertThat(light.getSwitchPosition()).isEqualTo(SwitchPosition.OFF);
    }

    @Test
    @DisplayName("turnOn() toggles switch to ON")
    void turnOnSetsSwitch() {
        light.turnOn();
        assertThat(light.isOn()).isTrue();
        assertThat(light.getSwitchPosition()).isEqualTo(SwitchPosition.ON);
    }

    @Test
    @DisplayName("turnOff() toggles switch to OFF")
    void turnOffSetsSwitch() {
        light.turnOn();
        light.turnOff();
        assertThat(light.isOn()).isFalse();
        assertThat(light.getSwitchPosition()).isEqualTo(SwitchPosition.OFF);
    }

    @Test
    @DisplayName("calling turnOn() twice is idempotent")
    void turnOnIsIdempotent() {
        light.turnOn();
        light.turnOn();
        assertThat(light.isOn()).isTrue();
    }

    @Test
    @DisplayName("calling turnOff() when already off is a no-op")
    void turnOffWhenAlreadyOff() {
        light.turnOff(); // should not throw
        assertThat(light.isOn()).isFalse();
    }

    @Test
    @DisplayName("getStatus() reflects current switch position")
    void statusContainsSwitchPosition() {
        light.turnOn();
        var status = light.getStatus();
        assertThat(status.getId()).isEqualTo("light-test");
        assertThat(status.getType()).isEqualTo("LIGHT");
        assertThat(status.isOn()).isTrue();
        assertThat(status.getDetails()).containsEntry("switchPosition", "ON");
    }
}
