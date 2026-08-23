package com.smarthome.controller;

import com.smarthome.model.ApplianceStatus;
import com.smarthome.service.SmartHomeService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * REST API for the smart-home appliance control system.
 *
 * <pre>
 * GET    /api/appliances                   – list all appliances
 * GET    /api/appliances/{id}              – status of one appliance
 * POST   /api/appliances/{id}/on           – turn on
 * POST   /api/appliances/{id}/off          – turn off
 * PUT    /api/appliances/{id}/speed/{lvl}  – set fan speed (0, 1, or 2)
 * POST   /api/system/update                – trigger system update manually (admin / testing)
 * </pre>
 */
@RestController
@RequestMapping("/api")
public class ApplianceController {

    private final SmartHomeService service;

    public ApplianceController(SmartHomeService service) {
        this.service = service;
    }

    /** Returns the current status of every registered appliance. */
    @GetMapping("/appliances")
    public ResponseEntity<List<ApplianceStatus>> listAll() {
        return ResponseEntity.ok(service.getAllStatuses());
    }

    /** Returns the current status of a single appliance. */
    @GetMapping("/appliances/{id}")
    public ResponseEntity<ApplianceStatus> getOne(@PathVariable String id) {
        return ResponseEntity.ok(service.getStatus(id));
    }

    /** Turns on the specified appliance. */
    @PostMapping("/appliances/{id}/on")
    public ResponseEntity<ApplianceStatus> turnOn(@PathVariable String id) {
        return ResponseEntity.ok(service.turnOn(id));
    }

    /** Turns off the specified appliance. */
    @PostMapping("/appliances/{id}/off")
    public ResponseEntity<ApplianceStatus> turnOff(@PathVariable String id) {
        return ResponseEntity.ok(service.turnOff(id));
    }

    /**
     * Sets the speed of a fan appliance.
     *
     * @param id    the fan's appliance ID
     * @param speed 0 (off), 1 (low), or 2 (high)
     */
    @PutMapping("/appliances/{id}/speed/{speed}")
    public ResponseEntity<ApplianceStatus> setFanSpeed(
            @PathVariable String id,
            @PathVariable int speed) {
        return ResponseEntity.ok(service.setFanSpeed(id, speed));
    }

    /**
     * Manually triggers the annual system update (turns off all appliances).
     * Useful for testing and admin operations without waiting for 1 January.
     */
    @PostMapping("/system/update")
    public ResponseEntity<Map<String, String>> triggerSystemUpdate() {
        service.turnOffAll();
        return ResponseEntity.ok(Map.of("message", "System update complete – all appliances powered off."));
    }
}
