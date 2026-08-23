package com.smarthome.config;

import com.smarthome.appliance.AirConditioner;
import com.smarthome.appliance.Appliance;
import com.smarthome.appliance.Fan;
import com.smarthome.appliance.Light;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

/**
 * Spring configuration that registers the demonstration appliances.
 *
 * <p>In a real system this would read from a database, config file, or
 * device-discovery service.  The list is provided to
 * {@link com.smarthome.service.SmartHomeService} via constructor injection,
 * so swapping these beans does not require touching the service.
 */
@Configuration
public class ApplianceConfig {

    @Bean
    public List<Appliance> appliances() {
        return List.of(
                new Light("light-1", "Living Room Light"),
                new Light("light-2", "Bedroom Light"),
                new Fan("fan-1",   "Ceiling Fan"),
                new AirConditioner("ac-1", "Main Air Conditioner")
        );
    }
}
