package org.bingo4.Timeline.History;

import org.bingo4.Utility.TextUtil;

import java.util.logging.Level;

public enum HistoryEventMetadata {

    PLAYER("player", String.class, "unknown"),
    TEAM("team", String.class, "unknown"),
    SCORE("score", Integer.class, 0);

    private final String eventName;
    private final Class<?> eventType;
    private final Object defaultValue;

    HistoryEventMetadata(String eventName, Class<?> eventType, Object defaultValue) {
        this.eventName = eventName;
        this.eventType = eventType;
        this.defaultValue = defaultValue;
    }

    public String getEventName() {
        return eventName;
    }

    public Class<?> getEventType() {
        return eventType;
    }

    public Object getDefaultValue() {
        return defaultValue;
    }

    public boolean validate(Object value) {
        if (!eventType.isInstance(value)) {
            TextUtil.debugText("Invalid type for " + eventName +
                    ". Expected: " + eventType +
                    ", got: " + value.getClass().getSimpleName(), Level.SEVERE);
            return false;
        }
        return true;
    }
}
