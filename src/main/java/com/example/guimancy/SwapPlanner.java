package com.example.guimancy;

import java.util.ArrayList;
import java.util.List;

/** Minecraft-independent planning for rearranging a list into a desired order. */
public final class SwapPlanner {

    private SwapPlanner() {
    }

    /**
     * Returns index pairs that transform the current [0..n) layout into the
     * supplied sorted-original-position order. The input is not modified.
     */
    public static List<int[]> planSwaps(List<Integer> sortedOriginalPositions) {
        List<Integer> currentLayout = new ArrayList<>();
        for (int index = 0; index < sortedOriginalPositions.size(); index++) {
            currentLayout.add(index);
        }

        List<int[]> swaps = new ArrayList<>();
        for (int targetPosition = 0;
             targetPosition < sortedOriginalPositions.size();
             targetPosition++) {
            int wantedPosition = sortedOriginalPositions.get(targetPosition);
            int currentPosition = currentLayout.indexOf(wantedPosition);

            if (currentPosition < 0) {
                throw new IllegalArgumentException(
                        "Sorted positions must be a permutation of [0, size): "
                                + sortedOriginalPositions
                );
            }

            if (currentPosition != targetPosition) {
                swaps.add(new int[]{targetPosition, currentPosition});
                java.util.Collections.swap(currentLayout, targetPosition, currentPosition);
            }
        }

        return List.copyOf(swaps);
    }
}
