package com.example.guimancy;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.Test;

class SortDirectionTrackerTest {

    @Test
    void switchingToAnotherButtonResetsDirectionToAscending() {
        SortDirectionTracker tracker = new SortDirectionTracker();
        List<Boolean> directions = new ArrayList<>();

        tracker.execute(SortTarget.PLAYER, SortingMode.ALPHABETICAL, directions::add);
        tracker.execute(SortTarget.PLAYER, SortingMode.ALPHABETICAL, directions::add);
        tracker.execute(SortTarget.PLAYER, SortingMode.CATEGORICAL, directions::add);
        tracker.execute(SortTarget.PLAYER, SortingMode.ALPHABETICAL, directions::add);
        tracker.execute(SortTarget.PLAYER, SortingMode.ALPHABETICAL, directions::add);

        assertEquals(List.of(true, false, true, true, false), directions);
    }

    @Test
    void switchingBetweenPlayerAndContainerTargetsResetsDirection() {
        SortDirectionTracker tracker = new SortDirectionTracker();
        List<Boolean> directions = new ArrayList<>();

        tracker.execute(SortTarget.PLAYER, SortingMode.STACK_SIZE, directions::add);
        tracker.execute(SortTarget.PLAYER, SortingMode.STACK_SIZE, directions::add);
        tracker.execute(SortTarget.CONTAINER, SortingMode.STACK_SIZE, directions::add);
        tracker.execute(SortTarget.CONTAINER, SortingMode.STACK_SIZE, directions::add);

        assertEquals(List.of(true, false, true, false), directions);
    }

    @Test
    void failedSortDoesNotAdvanceDirection() {
        SortDirectionTracker tracker = new SortDirectionTracker();
        List<Boolean> directions = new ArrayList<>();

        assertFalse(tracker.execute(
                SortTarget.PLAYER, SortingMode.RARITY,
                ascending -> { directions.add(ascending); return false; }
        ));
        assertTrue(tracker.execute(
                SortTarget.PLAYER, SortingMode.RARITY,
                ascending -> { directions.add(ascending); return true; }
        ));

        assertEquals(List.of(true, true), directions);
    }
}
