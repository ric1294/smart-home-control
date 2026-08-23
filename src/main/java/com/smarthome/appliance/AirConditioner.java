package com.smarthome.appliance;

import com.smarthome.model.ApplianceStatus;
import com.smarthome.model.ThermostatMode;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.concurrent.atomic.AtomicReference;

/**
 * A smart air conditioner controlled via a thermostat mode.
 *
 * <ul>
 *   <li><b>Turn on</b>  – thermostat mode set to {@code ON}.</li>
 *   <li><b>Turn off</b> – thermostat mode set to {@code OFF}.</li>
 * </ul>
 */
public class AirConditioner extends AbstractAppliance {

    private static final Logger log = LoggerFactory.getLogger(AirConditioner.class);

    private final AtomicReference<ThermostatMode> thermostatMode =
            new AtomicReference<>(ThermostatMode.OFF);

    public AirConditioner(String id, String name) {
        super(id, name, "AIR_CONDITIONER");
    }

    /** Returns the current thermostat mode. */
    public ThermostatMode getThermostatMode() {
        return thermostatMode.get();
    }

    @Override
    public boolean isOn() {
        return thermostatMode.get() == ThermostatMode.ON;
    }

    @Override
    public void turnOn() {
        if (thermostatMode.compareAndSet(ThermostatMode.OFF, ThermostatMode.ON)) {
            log.info("AirConditioner '{}' ({}) – thermostat set to ON", getName(), getId());
        } else {
            log.debug("AirConditioner '{}' ({}) – already ON, no-op", getName(), getId());
        }
    }

    /** Switches the thermostat to {@code OFF} mode. */
    @Override
    public void turnOff() {
        if (thermostatMode.compareAndSet(ThermostatMode.ON, ThermostatMode.OFF)) {
            log.info("AirConditioner '{}' ({}) – thermostat set to OFF", getName(), getId());
        } else {
            log.debug("AirConditioner '{}' ({}) – already OFF, no-op", getName(), getId());
        }
    }

    @Override
    public ApplianceStatus getStatus() {
        return super.getStatus()
                .withDetail("thermostatMode", thermostatMode.get().name());
    }
}
