package com.smarthome.appliance;

import com.smarthome.model.ApplianceStatus;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.concurrent.atomic.AtomicInteger;

/**
 * A smart ceiling fan with three speed settings.
 *
 * <ul>
 *   <li>{@code 0} – off</li>
 *   <li>{@code 1} – low</li>
 *   <li>{@code 2} – high</li>
 * </ul>
 *
 * <ul>
 *   <li><b>Turn on</b>  – sets speed to {@code 1} (low) if currently off.</li>
 *   <li><b>Turn off</b> – reduces speed to {@code 0}.</li>
 * </ul>
 */
public class Fan extends AbstractAppliance {

    private static final Logger log = LoggerFactory.getLogger(Fan.class);

    /** Valid speed range. */
    public static final int MIN_SPEED = 0;
    public static final int MAX_SPEED = 2;

    private final AtomicInteger speed = new AtomicInteger(MIN_SPEED);

    public Fan(String id, String name) {
        super(id, name, "FAN");
    }

    /** Returns the current speed (0, 1, or 2). */
    public int getSpeed() {
        return speed.get();
    }

    /**
     * Sets fan speed to the given level.
     *
     * @param level must be between {@link #MIN_SPEED} and {@link #MAX_SPEED} inclusive
     * @throws IllegalArgumentException if level is out of range
     */
    public void setSpeed(int level) {
        if (level < MIN_SPEED || level > MAX_SPEED) {
            throw new IllegalArgumentException(
                    "Fan speed must be between " + MIN_SPEED + " and " + MAX_SPEED + ", got: " + level);
        }
        int previous = speed.getAndSet(level);
        log.info("Fan '{}' ({}) – speed changed {} → {}", getName(), getId(), previous, level);
    }

    @Override
    public boolean isOn() {
        return speed.get() > MIN_SPEED;
    }

    /** Starts the fan at low speed (1) if it is currently off. */
    @Override
    public void turnOn() {
        if (!isOn()) {
            setSpeed(1);
            log.info("Fan '{}' ({}) – turned ON at speed 1", getName(), getId());
        } else {
            log.debug("Fan '{}' ({}) – already ON (speed {}), no-op", getName(), getId(), speed.get());
        }
    }

    /** Reduces speed to zero, stopping the fan. */
    @Override
    public void turnOff() {
        if (isOn()) {
            setSpeed(MIN_SPEED);
            log.info("Fan '{}' ({}) – speed reduced to 0 (OFF)", getName(), getId());
        } else {
            log.debug("Fan '{}' ({}) – already OFF, no-op", getName(), getId());
        }
    }

    @Override
    public ApplianceStatus getStatus() {
        return super.getStatus()
                .withDetail("speed", speed.get());
    }
}
