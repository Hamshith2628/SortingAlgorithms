package com.visualizer.sorting.model;

import java.util.List;

/**
 * Complete response for a sorting execution, including algorithm metadata and step snapshots.
 */
public class SortResponse {

    private String algorithm;
    private String timeComplexity;
    private String spaceComplexity;
    private int totalComparisons;
    private int totalSwaps;
    private List<SortStep> steps;

    public SortResponse() {
    }

    public SortResponse(String algorithm,
                        String timeComplexity,
                        String spaceComplexity,
                        int totalComparisons,
                        int totalSwaps,
                        List<SortStep> steps) {
        this.algorithm = algorithm;
        this.timeComplexity = timeComplexity;
        this.spaceComplexity = spaceComplexity;
        this.totalComparisons = totalComparisons;
        this.totalSwaps = totalSwaps;
        this.steps = steps;
    }

    public String getAlgorithm() {
        return algorithm;
    }

    public void setAlgorithm(String algorithm) {
        this.algorithm = algorithm;
    }

    public String getTimeComplexity() {
        return timeComplexity;
    }

    public void setTimeComplexity(String timeComplexity) {
        this.timeComplexity = timeComplexity;
    }

    public String getSpaceComplexity() {
        return spaceComplexity;
    }

    public void setSpaceComplexity(String spaceComplexity) {
        this.spaceComplexity = spaceComplexity;
    }

    public int getTotalComparisons() {
        return totalComparisons;
    }

    public void setTotalComparisons(int totalComparisons) {
        this.totalComparisons = totalComparisons;
    }

    public int getTotalSwaps() {
        return totalSwaps;
    }

    public void setTotalSwaps(int totalSwaps) {
        this.totalSwaps = totalSwaps;
    }

    public List<SortStep> getSteps() {
        return steps;
    }

    public void setSteps(List<SortStep> steps) {
        this.steps = steps;
    }
}
