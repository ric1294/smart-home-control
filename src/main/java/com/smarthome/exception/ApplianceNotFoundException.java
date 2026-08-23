package com.smarthome.exception;

/**
 * Thrown when a requested appliance ID does not exist in the registry.
 */
public class ApplianceNotFoundException extends RuntimeException {

    public ApplianceNotFoundException(String applianceId) {
        super("Appliance not found with id: " + applianceId);
    }
}
