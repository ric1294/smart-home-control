package com.smarthome.exception;

/**
 * Thrown when a caller requests an invalid fan speed level.
 */
public class InvalidFanSpeedException extends RuntimeException {

    public InvalidFanSpeedException(int speed) {
        super("Invalid fan speed: " + speed + ". Valid speeds are 0, 1, 2.");
    }
}
