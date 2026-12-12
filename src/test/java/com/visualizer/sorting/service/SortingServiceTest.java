package com.visualizer.sorting.service;

import com.visualizer.sorting.model.SortResponse;
import com.visualizer.sorting.model.SortStep;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Set;
import java.util.stream.IntStream;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class SortingServiceTest {

    private static final Set<String> VALID_ACTIONS = Set.of("compare", "swap", "overwrite", "sorted");

    private final SortingService sortingService = new SortingService();

    @ParameterizedTest
    @ValueSource(strings = {"bubble", "selection", "insertion", "merge", "quick", "BUBBLE", "Merge"})
    void sortsRandomUnsortedArrayAndProducesValidSnapshots(String algorithm) {
        List<Integer> input = List.of(42, 10, 88, 17, 63, 5, 99, 24, 51, 33);
        verifyAlgorithmOnInput(algorithm, input);
    }

    @ParameterizedTest
    @ValueSource(strings = {"bubble", "selection", "insertion", "merge", "quick"})
    void sortsAlreadySortedArray(String algorithm) {
        List<Integer> input = List.of(5, 12, 23, 34, 45, 56, 67, 78);
        verifyAlgorithmOnInput(algorithm, input);
    }

    @ParameterizedTest
    @ValueSource(strings = {"bubble", "selection", "insertion", "merge", "quick"})
    void sortsReverseSortedArray(String algorithm) {
        List<Integer> input = List.of(90, 80, 70, 60, 50, 40, 30, 20, 10);
        verifyAlgorithmOnInput(algorithm, input);
    }

    @ParameterizedTest
    @ValueSource(strings = {"bubble", "selection", "insertion", "merge", "quick"})
    void sortsArrayWithDuplicatesAndNegativeValues(String algorithm) {
        List<Integer> input = List.of(25, -5, 25, 10, 10, -5, 0, 100, 25);
        verifyAlgorithmOnInput(algorithm, input);
    }

    @ParameterizedTest
    @ValueSource(strings = {"bubble", "selection", "insertion", "merge", "quick"})
    void sortsMinimumSizeArray(String algorithm) {
        List<Integer> input = List.of(9, 3, 7, 1, 5);
        verifyAlgorithmOnInput(algorithm, input);
    }

    @Test
    void rejectsInvalidAlgorithmAndInvalidInputs() {
        assertThrows(IllegalArgumentException.class, () -> sortingService.sort("heap", List.of(5, 4, 3, 2, 1)));
        assertThrows(IllegalArgumentException.class, () -> sortingService.sort("bubble", null));
        assertThrows(IllegalArgumentException.class, () -> sortingService.sort("bubble", List.of(1, 2, 3, 4)));
        assertThrows(IllegalArgumentException.class, () -> sortingService.sort("bubble", Arrays.asList(1, 2, null, 4, 5)));

        List<Integer> oversized = new ArrayList<>();
        for (int i = 0; i < 151; i++) {
            oversized.add(i);
        }
        assertThrows(IllegalArgumentException.class, () -> sortingService.sort("quick", oversized));
    }

    private void verifyAlgorithmOnInput(String algorithm, List<Integer> input) {
        SortResponse response = sortingService.sort(algorithm, input);

        assertNotNull(response);
        assertFalse(response.getSteps().isEmpty());

        int[] expectedSorted = input.stream().mapToInt(Integer::intValue).sorted().toArray();
        List<SortStep> steps = response.getSteps();

        int prevComparisons = 0;
        int prevSwaps = 0;

        for (int i = 0; i < steps.size(); i++) {
            SortStep step = steps.get(i);
            assertNotNull(step.getArray());
            assertEquals(input.size(), step.getArray().length);
            assertTrue(VALID_ACTIONS.contains(step.getAction()), "Unexpected action: " + step.getAction());
            assertTrue(step.getComparisons() >= prevComparisons, "Comparisons must be monotonic");
            assertTrue(step.getSwaps() >= prevSwaps, "Swaps must be monotonic");
            prevComparisons = step.getComparisons();
            prevSwaps = step.getSwaps();

            // Swap-based algorithms preserve the exact multiset at every step;
            // overwrite-based algorithms (merge, insertion) temporarily buffer values while shifting/merging.
            if (!"merge".equalsIgnoreCase(algorithm) && !"insertion".equalsIgnoreCase(algorithm)) {
                int[] sortedSnapshot = step.getArray().clone();
                Arrays.sort(sortedSnapshot);
                assertArrayEquals(expectedSorted, sortedSnapshot);
            }
        }

        // Verify snapshots were cloned rather than sharing a mutable array reference.
        if (steps.size() > 1) {
            int[] firstSnapshot = steps.get(0).getArray();
            int[] lastSnapshot = steps.get(steps.size() - 1).getArray();
            assertFalse(firstSnapshot == lastSnapshot, "Steps must not share the same array instance");
        }

        SortStep finalStep = steps.get(steps.size() - 1);
        assertEquals("sorted", finalStep.getAction());
        assertArrayEquals(expectedSorted, finalStep.getArray());
        assertEquals(
                IntStream.range(0, input.size()).boxed().toList(),
                finalStep.getSortedIndices()
        );
        assertEquals(Collections.emptyList(), finalStep.getActiveIndices());
        assertEquals(response.getTotalComparisons(), finalStep.getComparisons());
        assertEquals(response.getTotalSwaps(), finalStep.getSwaps());
    }
}
