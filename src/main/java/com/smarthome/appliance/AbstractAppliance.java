package com.smarthome.appliance;

import com.smarthome.model.ApplianceStatus;

import java.util.Objects;

/**
 * Shared scaffolding for all appliance implementations.
 *
 * <p>Handles identity, naming, and the base {@link #getStatus()} snapshot so
 * concrete subclasses only need to implement their own {@link #turnOn()} /
 * {@link #turnOff()} logic and the {@link #isOn()} predicate.
 */
public abstract class AbstractAppliance implements Appliance {

    private final String id;
    private final String name;
    private final String type;

    protected AbstractAppliance(String id, String name, String type) {
        this.id   = Objects.requireNonNull(id,   "id must not be null");
        this.name = Objects.requireNonNull(name, "name must not be null");
        this.type = Objects.requireNonNull(type, "type must not be null");
    }

    @Override
    public String getId() {
        return id;
    }

    @Override
    public String getName() {
        return name;
    }

    /**
     * Builds a generic status snapshot.  Subclasses may override this to add
     * appliance-specific detail fields (e.g. fan speed, thermostat mode) by
     * calling {@code super.getStatus()} and enriching the result, or simply
     * rely on {@link ApplianceStatus#withDetail(String, Object)}.
     */
    @Override
    public ApplianceStatus getStatus() {
        return ApplianceStatus.builder()
                .id(id)
                .name(name)
                .type(type)
                .on(isOn())
                .build();
    }
}
