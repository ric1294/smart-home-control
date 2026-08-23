package com.smarthome.model;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

/**
 * Immutable snapshot of an appliance's current state, used as the REST
 * response body.  A {@code details} map carries appliance-specific fields
 * (e.g. fan speed, thermostat mode) without requiring separate DTO classes
 * for each appliance type.
 */
public class ApplianceStatus {

    private final String id;
    private final String name;
    private final String type;
    private final boolean on;
    private final Map<String, Object> details;

    private ApplianceStatus(Builder builder) {
        this.id      = builder.id;
        this.name    = builder.name;
        this.type    = builder.type;
        this.on      = builder.on;
        this.details = Collections.unmodifiableMap(new HashMap<>(builder.details));
    }

    // --- Accessors ---

    public String getId()              { return id;      }
    public String getName()            { return name;    }
    public String getType()            { return type;    }
    public boolean isOn()              { return on;      }
    public Map<String, Object> getDetails() { return details; }

    /** Returns a copy of this status with one extra detail entry added. */
    public ApplianceStatus withDetail(String key, Object value) {
        Builder b = Builder.from(this);
        b.details.put(key, value);
        return b.build();
    }

    // --- Builder ---

    public static Builder builder() { return new Builder(); }

    public static final class Builder {
        private String id;
        private String name;
        private String type;
        private boolean on;
        private final Map<String, Object> details = new HashMap<>();

        public Builder id(String id)       { this.id = id;       return this; }
        public Builder name(String name)   { this.name = name;   return this; }
        public Builder type(String type)   { this.type = type;   return this; }
        public Builder on(boolean on)      { this.on = on;       return this; }
        public Builder detail(String k, Object v) { details.put(k, v); return this; }

        public ApplianceStatus build() { return new ApplianceStatus(this); }

        static Builder from(ApplianceStatus s) {
            Builder b = new Builder();
            b.id   = s.id;
            b.name = s.name;
            b.type = s.type;
            b.on   = s.on;
            b.details.putAll(s.details);
            return b;
        }
    }
}
