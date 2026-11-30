package org.bingo4.Timeline.History;

import java.util.Set;

import static org.bingo4.Timeline.History.HistoryEventMetadata.*;

public enum HistoryEventType {

//    PLAYER_JOIN,
//    PLAYER_DEATH,
//    PLAYER_KILL,
//
//    ITEM_OBTAINED,
//    ITEM_CRAFTED,
//
//    CAMP_CAPTURED,
//    CAMP_CONTESTED,
//
//    TEAM_SCORE_CHANGED,
//
//    GAME_STARTED,
//    GAME_ENDED,
//
//    CUSTOM;
//

    ITEM_OBTAINED(Set.of(PLAYER)),
    TEAM_SCORE_CHANGED(Set.of(PLAYER, SCORE, TEAM));

    private final Set<HistoryEventMetadata> expectedType;
    HistoryEventType(Set<HistoryEventMetadata> expectedType) {
        this.expectedType = expectedType;
    }

    public void validateMetadata(Set<HistoryEventMetadata> metadata) {
        if (!(expectedType.containsAll(metadata) && expectedType.size() == metadata.size())) {
            throw new IllegalArgumentException(String.format("Metadata %s does not have all of the expected data %s",
                    metadata, expectedType));
        }
    }
}
