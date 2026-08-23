package com.smarthome.service;

import com.smarthome.appliance.Appliance;
import com.smarthome.appliance.Fan;
import com.smarthome.exception.ApplianceNotFoundException;
import com.smarthome.exception.InvalidFanSpeedException;
import com.smarthome.model.ApplianceStatus;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.Collection;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Core business logic for the smart-home system.
 *
 * <p>Appliances are held in an insertion-ordered {@link LinkedHashMap} keyed by
 * their stable ID.  All mutating methods are {@code synchronized} to prevent
 * race conditions between API calls and the annual scheduler.  If throughput
 * ever demands it, this could be replaced with a
 * {@link java.util.concurrent.ConcurrentHashMap} and per-appliance locking.
 *
 * <p>The registry is populated at construction time.  In a production system
 * this would typically be loaded from a database or config file; here a small
 * fixed set is hard-coded to keep the demo self-contained.
 */
@Service
public class SmartHomeService {

    private static final Logger log = LoggerFactory.getLogger(SmartHomeService.class);

    private final Map<String, Appliance> registry;

    /** Constructs the service and pre-registers the demonstration appliances. */
    public SmartHomeService(Collection<Appliance> appliances) {
        Map<String, Appliance> map = new LinkedHashMap<>();
        for (Appliance a : appliances) {
            map.put(a.getId(), a);
        }
        this.registry = Collections.unmodifiableMap(map);
        log.info("SmartHomeService initialised with {} appliance(s): {}",
                registry.size(),
                registry.keySet());
    }

    // -------------------------------------------------------------------------
    // Queries
    // -------------------------------------------------------------------------

    /** Returns a status snapshot for every registered appliance. */
    public synchronized List<ApplianceStatus> getAllStatuses() {
        return registry.values().stream()
                .map(Appliance::getStatus)
                .collect(Collectors.toList());
    }

    /** Returns a status snapshot for the requested appliance. */
    public synchronized ApplianceStatus getStatus(String id) {
        return findOrThrow(id).getStatus();
    }

    // -------------------------------------------------------------------------
    // Commands
    // -------------------------------------------------------------------------

    /** Turns on the appliance with the given ID. */
    public synchronized ApplianceStatus turnOn(String id) {
        Appliance appliance = findOrThrow(id);
        appliance.turnOn();
        return appliance.getStatus();
    }

    /** Turns off the appliance with the given ID. */
    public synchronized ApplianceStatus turnOff(String id) {
        Appliance appliance = findOrThrow(id);
        appliance.turnOff();
        return appliance.getStatus();
    }

    /**
     * Sets the speed of a fan appliance.
     *
     * @throws ApplianceNotFoundException if the ID is unknown
     * @throws IllegalArgumentException   if the appliance is not a {@link Fan}
     * @throws InvalidFanSpeedException   if the speed value is out of range
     */
    public synchronized ApplianceStatus setFanSpeed(String id, int speed) {
        Appliance appliance = findOrThrow(id);
        if (!(appliance instanceof Fan fan)) {
            throw new IllegalArgumentException(
                    "Appliance '" + id + "' is not a Fan (type: " + appliance.getStatus().getType() + ")");
        }
        if (speed < Fan.MIN_SPEED || speed > Fan.MAX_SPEED) {
            throw new InvalidFanSpeedException(speed);
        }
        fan.setSpeed(speed);
        return fan.getStatus();
    }

    /**
     * Turns off all registered appliances.  Called by the annual system-update
     * scheduler; exposed here for testability and as a potential admin endpoint.
     */
    public synchronized void turnOffAll() {
        log.info("Turning off all {} appliance(s) for system update", registry.size());
        registry.values().forEach(Appliance::turnOff);
    }

    // -------------------------------------------------------------------------
    // Helpers
    // -------------------------------------------------------------------------

    private Appliance findOrThrow(String id) {
        Appliance appliance = registry.get(id);
        if (appliance == null) {
            throw new ApplianceNotFoundException(id);
        }
        return appliance;
    }
}
