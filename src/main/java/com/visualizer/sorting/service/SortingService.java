package com.visualizer.sorting.service;

import com.visualizer.sorting.model.SortResponse;
import com.visualizer.sorting.model.SortStep;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.TreeSet;
import java.util.function.Consumer;

/**
 * Executes sorting algorithms while capturing immutable array state snapshots for visualization.
 */
@Service
public class SortingService {

    private record AlgorithmSpec(
            String key,
            String timeComplexity,
            String spaceComplexity,
            Consumer<SortContext> executor
    ) {
    }

    private final Map<String, AlgorithmSpec> algorithms;

    public SortingService() {
        Map<String, AlgorithmSpec> specs = new LinkedHashMap<>();
        specs.put("bubble", new AlgorithmSpec("bubble", "O(n²)", "O(1)", this::bubbleSort));
        specs.put("selection", new AlgorithmSpec("selection", "O(n²)", "O(1)", this::selectionSort));
        specs.put("insertion", new AlgorithmSpec("insertion", "O(n²)", "O(1)", this::insertionSort));
        specs.put("merge", new AlgorithmSpec("merge", "O(n log n)", "O(n)", this::mergeSortEntry));
        specs.put("quick", new AlgorithmSpec("quick", "O(n log n)", "O(log n)", this::quickSortEntry));
        this.algorithms = Map.copyOf(specs);
    }

    public boolean isSupportedAlgorithm(String algorithm) {
        if (algorithm == null) {
            return false;
        }
        return algorithms.containsKey(algorithm.trim().toLowerCase(Locale.ROOT));
    }

    public SortResponse sort(String algorithm, List<Integer> input) {
        if (algorithm == null) {
            throw new IllegalArgumentException("Algorithm must not be null.");
        }
        String normalized = algorithm.trim().toLowerCase(Locale.ROOT);
        AlgorithmSpec spec = algorithms.get(normalized);
        if (spec == null) {
            throw new IllegalArgumentException(
                    "Unsupported algorithm '" + algorithm + "'. Supported algorithms: bubble, selection, insertion, merge, quick."
            );
        }
        if (input == null || input.size() < 5 || input.size() > 150) {
            throw new IllegalArgumentException("Array must be non-null with size between 5 and 150.");
        }

        int[] arr = new int[input.size()];
        for (int i = 0; i < input.size(); i++) {
            Integer val = input.get(i);
            if (val == null) {
                throw new IllegalArgumentException("Array elements must not be null (found null at index " + i + ").");
            }
            arr[i] = val;
        }

        SortContext ctx = new SortContext(arr);
        spec.executor().accept(ctx);
        ctx.recordFinalSorted();

        return new SortResponse(
                spec.key(),
                spec.timeComplexity(),
                spec.spaceComplexity(),
                ctx.comparisons,
                ctx.swaps,
                ctx.steps
        );
    }

    private void bubbleSort(SortContext ctx) {
        int n = ctx.arr.length;
        for (int i = 0; i < n - 1; i++) {
            boolean swapped = false;
            for (int j = 0; j < n - 1 - i; j++) {
                ctx.recordCompare(j, j + 1);
                if (ctx.arr[j] > ctx.arr[j + 1]) {
                    ctx.swap(j, j + 1);
                    swapped = true;
                }
            }
            ctx.markSorted(n - 1 - i);
            if (!swapped) {
                for (int k = 0; k < n - 1 - i; k++) {
                    ctx.markSorted(k);
                }
                break;
            }
        }
        ctx.markSorted(0);
    }

    private void selectionSort(SortContext ctx) {
        int n = ctx.arr.length;
        for (int i = 0; i < n - 1; i++) {
            int minIdx = i;
            for (int j = i + 1; j < n; j++) {
                ctx.recordCompare(minIdx, j);
                if (ctx.arr[j] < ctx.arr[minIdx]) {
                    minIdx = j;
                }
            }
            if (minIdx != i) {
                ctx.swap(i, minIdx);
            }
            ctx.markSorted(i);
        }
        ctx.markSorted(n - 1);
    }

    private void insertionSort(SortContext ctx) {
        int n = ctx.arr.length;
        for (int i = 1; i < n; i++) {
            int key = ctx.arr[i];
            int j = i - 1;
            while (j >= 0) {
                ctx.recordCompare(j, j + 1);
                if (ctx.arr[j] > key) {
                    ctx.overwrite(j + 1, ctx.arr[j]);
                    j--;
                } else {
                    break;
                }
            }
            if (j + 1 != i) {
                ctx.overwrite(j + 1, key);
            }
        }
    }

    private void mergeSortEntry(SortContext ctx) {
        mergeSort(ctx, 0, ctx.arr.length - 1);
    }

    private void mergeSort(SortContext ctx, int left, int right) {
        if (left >= right) {
            return;
        }
        int mid = left + (right - left) / 2;
        mergeSort(ctx, left, mid);
        mergeSort(ctx, mid + 1, right);
        merge(ctx, left, mid, right);
    }

    private void merge(SortContext ctx, int left, int mid, int right) {
        int leftLen = mid - left + 1;
        int rightLen = right - mid;
        int[] leftArr = new int[leftLen];
        int[] rightArr = new int[rightLen];

        System.arraycopy(ctx.arr, left, leftArr, 0, leftLen);
        System.arraycopy(ctx.arr, mid + 1, rightArr, 0, rightLen);

        int i = 0;
        int j = 0;
        int k = left;

        while (i < leftLen && j < rightLen) {
            ctx.recordCompare(left + i, mid + 1 + j);
            if (leftArr[i] <= rightArr[j]) {
                ctx.overwrite(k++, leftArr[i++]);
            } else {
                ctx.overwrite(k++, rightArr[j++]);
            }
        }

        while (i < leftLen) {
            ctx.overwrite(k++, leftArr[i++]);
        }

        while (j < rightLen) {
            ctx.overwrite(k++, rightArr[j++]);
        }
    }

    private void quickSortEntry(SortContext ctx) {
        quickSort(ctx, 0, ctx.arr.length - 1);
    }

    private void quickSort(SortContext ctx, int low, int high) {
        if (low > high) {
            return;
        }
        if (low == high) {
            ctx.markSorted(low);
            return;
        }
        int pivotIndex = partition(ctx, low, high);
        ctx.markSorted(pivotIndex);
        quickSort(ctx, low, pivotIndex - 1);
        quickSort(ctx, pivotIndex + 1, high);
    }

    private int partition(SortContext ctx, int low, int high) {
        // Choose middle element as pivot to avoid worst-case behavior on already-sorted inputs.
        int mid = low + (high - low) / 2;
        if (mid != high) {
            ctx.swap(mid, high);
        }

        int pivot = ctx.arr[high];
        int i = low - 1;
        for (int j = low; j < high; j++) {
            ctx.recordCompare(j, high);
            if (ctx.arr[j] <= pivot) {
                i++;
                if (i != j) {
                    ctx.swap(i, j);
                }
            }
        }
        if (i + 1 != high) {
            ctx.swap(i + 1, high);
        }
        return i + 1;
    }

    private static final class SortContext {
        private final int[] arr;
        private final List<SortStep> steps = new ArrayList<>();
        private final TreeSet<Integer> sortedIndices = new TreeSet<>();
        private int comparisons = 0;
        private int swaps = 0;

        private SortContext(int[] arr) {
            this.arr = arr;
        }

        private void recordCompare(int firstIndex, int secondIndex) {
            comparisons++;
            steps.add(new SortStep(
                    arr.clone(),
                    List.of(firstIndex, secondIndex),
                    List.copyOf(sortedIndices),
                    "compare",
                    comparisons,
                    swaps
            ));
        }

        private void swap(int i, int j) {
            int tmp = arr[i];
            arr[i] = arr[j];
            arr[j] = tmp;
            swaps++;
            steps.add(new SortStep(
                    arr.clone(),
                    List.of(i, j),
                    List.copyOf(sortedIndices),
                    "swap",
                    comparisons,
                    swaps
            ));
        }

        private void overwrite(int index, int value) {
            arr[index] = value;
            swaps++;
            steps.add(new SortStep(
                    arr.clone(),
                    List.of(index),
                    List.copyOf(sortedIndices),
                    "overwrite",
                    comparisons,
                    swaps
            ));
        }

        private void markSorted(int index) {
            sortedIndices.add(index);
        }

        private void recordFinalSorted() {
            for (int i = 0; i < arr.length; i++) {
                sortedIndices.add(i);
            }
            steps.add(new SortStep(
                    arr.clone(),
                    List.of(),
                    List.copyOf(sortedIndices),
                    "sorted",
                    comparisons,
                    swaps
            ));
        }
    }
}
