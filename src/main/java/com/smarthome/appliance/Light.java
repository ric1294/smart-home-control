package com.smarthome.appliance;

import com.smarthome.model.ApplianceStatus;
import com.smarthome.model.SwitchPosition;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.concurrent.atomic.AtomicReference;

/**
 * A smart light whose power is governed by a physical toggle switch.
 *
 * <ul>
 *   <li><b>Turn on</b>  – toggle switch to {@code ON}.</li>
 *   <li><b>Turn off</b> – toggle switch to {@code OFF}.</li>
 * </ul>
 *
 * State is stored in an {@link AtomicReference} so reads and writes are
 * safe when the scheduler and an API request race.
 */
public class Light extends AbstractAppliance {

    private static final Logger log = LoggerFactory.getLogger(Light.class);

    private final AtomicReference<SwitchPosition> switchPosition =
            new AtomicReference<>(SwitchPosition.OFF);

    public Light(String id, String name) {
        super(id, name, "LIGHT");
    }

    /** Returns the current physical position of the toggle switch. */
    public SwitchPosition getSwitchPosition() {
        return switchPosition.get();
    }

    @Override
    public boolean isOn() {
        return switchPosition.get() == SwitchPosition.ON;
    }

    @Override
    public void turnOn() {
        if (switchPosition.compareAndSet(SwitchPosition.OFF, SwitchPosition.ON)) {
            log.info("Light '{}' ({}) – switch toggled ON", getName(), getId());
        } else {
            log.debug("Light '{}' ({}) – already ON, no-op", getName(), getId());
        }
    }

    @Override
    public void turnOff() {
        if (switchPosition.compareAndSet(SwitchPosition.ON, SwitchPosition.OFF)) {
            log.info("Light '{}' ({}) – switch toggled OFF", getName(), getId());
        } else {
            log.debug("Light '{}' ({}) – already OFF, no-op", getName(), getId());
        }
    }

    @Override
    public ApplianceStatus getStatus() {
        return super.getStatus()
                .withDetail("switchPosition", switchPosition.get().name());
    }
}
