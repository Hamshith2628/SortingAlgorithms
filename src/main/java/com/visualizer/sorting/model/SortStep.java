package com.visualizer.sorting.model;

import java.util.List;

/**
 * Immutable snapshot of the sorting state at a single recorded step.
 */
public class SortStep {

    private int[] array;
    private List<Integer> activeIndices;
    private List<Integer> sortedIndices;
    private String action;
    private int comparisons;
    private int swaps;

    public SortStep() {
    }

    public SortStep(int[] array,
                    List<Integer> activeIndices,
                    List<Integer> sortedIndices,
                    String action,
                    int comparisons,
                    int swaps) {
        this.array = array;
        this.activeIndices = activeIndices;
        this.sortedIndices = sortedIndices;
        this.action = action;
        this.comparisons = comparisons;
        this.swaps = swaps;
    }

    public int[] getArray() {
        return array;
    }

    public void setArray(int[] array) {
        this.array = array;
    }

    public List<Integer> getActiveIndices() {
        return activeIndices;
    }

    public void setActiveIndices(List<Integer> activeIndices) {
        this.activeIndices = activeIndices;
    }

    public List<Integer> getSortedIndices() {
        return sortedIndices;
    }

    public void setSortedIndices(List<Integer> sortedIndices) {
        this.sortedIndices = sortedIndices;
    }

    public String getAction() {
        return action;
    }

    public void setAction(String action) {
        this.action = action;
    }

    public int getComparisons() {
        return comparisons;
    }

    public void setComparisons(int comparisons) {
        this.comparisons = comparisons;
    }

    public int getSwaps() {
        return swaps;
    }

    public void setSwaps(int swaps) {
        this.swaps = swaps;
    }
}
