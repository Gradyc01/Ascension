package org.bingo4.Timeline.History;

import java.time.Instant;
import java.util.HashSet;
import java.util.Map;

public class HistoryEvent {

    private final long sequence;
    private final Instant timestamp;
    private final HistoryEventType type;
    private final String description;
    private final Map<HistoryEventMetadata, Object> metadata;

    public HistoryEvent(
            long sequence,
            HistoryEventType type,
            String description,
            Map<HistoryEventMetadata, Object> metadata
    ) {
        this.sequence = sequence;
        this.timestamp = Instant.now();
        this.type = type;
        this.description = description;
        this.metadata = metadata;
        validateMetadata();
    }

    private void validateMetadata() {
        type.validateMetadata(metadata.keySet());
        for (Map.Entry<HistoryEventMetadata, Object> entry : new HashSet<>(metadata.entrySet())) {
            if (!entry.getKey().validate(entry.getValue())) {
                metadata.put(entry.getKey(), entry.getKey().getDefaultValue());
            }
        }
    }

    public Object getValue(HistoryEventMetadata metaData, Class<?> valueType) {
        if (metaData.getEventType() == valueType) {
            return this.metadata.get(metaData);
        }
        return null;
    }

    public long getSequence() {
        return sequence;
    }

    public Instant getTimestamp() {
        return timestamp;
    }

    public HistoryEventType getType() {
        return type;
    }

    public String getDescription() {
        return description;
    }

    public Map<HistoryEventMetadata, Object> getMetadata() {
        return metadata;
    }

}
