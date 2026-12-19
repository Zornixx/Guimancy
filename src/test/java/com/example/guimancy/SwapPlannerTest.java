package com.example.guimancy;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.Test;

class SwapPlannerTest {

    @Test
    void alreadySortedListProducesNoSwaps() {
        assertEquals(0, SwapPlanner.planSwaps(List.of(0, 1, 2, 3)).size());
    }

    @Test
    void reversedListCanBeReordered() {
        List<Integer> values = new ArrayList<>(List.of(0, 1, 2, 3));
        apply(values, SwapPlanner.planSwaps(List.of(3, 2, 1, 0)));
        assertEquals(List.of(3, 2, 1, 0), values);
    }

    @Test
    void everySwapPlanReproducesTheRequestedOrder() {
        List<List<Integer>> cases = List.of(
                List.of(2, 0, 1),
                List.of(1, 3, 0, 2),
                List.of(4, 2, 0, 3, 1),
                List.of(0),
                List.of()
        );

        for (List<Integer> requestedOrder : cases) {
            List<Integer> values = new ArrayList<>();
            for (int index = 0; index < requestedOrder.size(); index++) {
                values.add(index);
            }

            apply(values, SwapPlanner.planSwaps(requestedOrder));
            assertEquals(requestedOrder, values);
        }
    }

    private static void apply(List<Integer> values, List<int[]> swaps) {
        for (int[] swap : swaps) {
            java.util.Collections.swap(values, swap[0], swap[1]);
        }
    }
}
