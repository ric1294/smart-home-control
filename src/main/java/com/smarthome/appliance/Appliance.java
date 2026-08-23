package com.smarthome.appliance;

import com.smarthome.model.ApplianceStatus;

/**
 * Contract that every smart-home appliance must satisfy.
 *
 * <p>Each concrete appliance is responsible for implementing its own physical
 * on/off mechanism (e.g. toggling a switch, zeroing fan speed, changing a
 * thermostat mode). The interface is intentionally kept narrow so new appliance
 * types can be added without touching existing code (Open/Closed Principle).
 */
public interface Appliance {

    /** Stable, unique identifier for this appliance instance. */
    String getId();

    /** Human-readable name (e.g. "Living Room Light"). */
    String getName();

    /**
     * Returns {@code true} when the appliance is in an active/powered state.
     * The definition of "on" is appliance-specific.
     */
    boolean isOn();

    /**
     * Activates the appliance using its natural power-on mechanism.
     * Calling this on an already-on appliance is a no-op.
     */
    void turnOn();

    /**
     * Deactivates the appliance using its own unique shutdown mechanism.
     * Calling this on an already-off appliance is a no-op.
     */
    void turnOff();

    /**
     * Returns a snapshot of the appliance's current state suitable for
     * serialisation as an API response.
     */
    ApplianceStatus getStatus();
}
