package com.example.guimancy;

import java.util.function.Predicate;

/**
 * Tracks the next sort direction. Changing the selected button (mode or
 * inventory target) resets the next operation to ascending; repeating the
 * same button alternates direction after each successful sort.
 */
public final class SortDirectionTracker {

    private SortTarget lastTarget;
    private SortingMode lastMode;
    private boolean nextAscending = true;

    public boolean execute(
            SortTarget target,
            SortingMode mode,
            Predicate<Boolean> sortingAction
    ) {
        if (target != lastTarget || mode != lastMode) {
            lastTarget = target;
            lastMode = mode;
            nextAscending = true;
        }

        boolean ascending = nextAscending;
        boolean succeeded = sortingAction.test(ascending);
        if (succeeded) {
            nextAscending = !ascending;
        }
        return succeeded;
    }

    public void reset() {
        lastTarget = null;
        lastMode = null;
        nextAscending = true;
    }
}
