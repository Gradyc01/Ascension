package org.bingo4.Timeline.History;

import org.bingo4.Utility.TextUtil;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.atomic.AtomicLong;

public class HistoryKeeper {

    private final List<HistoryEvent> events = new ArrayList<>();
    private final AtomicLong sequence = new AtomicLong(0);

    public HistoryKeeper() {

    }

    public void log(HistoryEventType type, String description, Map<HistoryEventMetadata, Object> metadata) {
        HistoryEvent event = new HistoryEvent(
                sequence.incrementAndGet(),
                type,
                description,
                metadata
        );
        TextUtil.debugText(String.format("[History Keeper] Log added. EventType %s, Description: %s",
                type.name(), description));

        events.add(event);
    }

    public List<HistoryEvent> getEvents() {
        return List.copyOf(events);
    }

    public List<HistoryEvent> getEvents(HistoryEventType type) {
        return events.stream()
                .filter(event -> event.getType() == type)
                .toList();
    }

    public List<HistoryEvent> getEvents(HistoryEventType type, Map<HistoryEventMetadata, Object> metadataParameters) {
        return events.stream()
                .filter(event -> {
                    if (event.getType() == type) {
                        Map<HistoryEventMetadata, Object> metadata = event.getMetadata();
                        for (Map.Entry<HistoryEventMetadata, Object> entry : metadataParameters.entrySet()) {
                            Object object = metadata.get(entry.getKey());
                            if (!entry.getKey().equals(object)) {
                                return false;
                            }
                        }
                        return true;
                    }
                    return false;
                })
                .toList();
    }

    public List<HistoryEvent> getEvents(HistoryEventType type, Instant timeStamp) {
        return events.stream()
                .filter(event -> event.getTimestamp().isAfter(timeStamp) && event.getType() == type)
                .toList();
    }

    public HistoryEvent getLatestEvent() {
        if (events.isEmpty()) return null;

        return events.getLast();
    }

    public HistoryEvent getLatestEvent(HistoryEventType type) {
        List<HistoryEvent> events = getEvents(type);
        if (events.isEmpty()) {
            return null;
        }
        return events.getLast();
    }

    public HistoryEvent getLatestEvent(HistoryEventType type, Map<HistoryEventMetadata, Object> metadataParameters) {
        List<HistoryEvent> events = getEvents(type, metadataParameters);
        if (events.isEmpty()) {
            return null;
        }
        return events.getLast();
    }

    public void clear() {
        events.clear();
        TextUtil.debugText("[History Keeper] All history cleared");
    }
}
