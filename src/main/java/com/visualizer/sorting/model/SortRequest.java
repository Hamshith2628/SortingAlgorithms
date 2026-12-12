package com.visualizer.sorting.model;

import java.util.List;

/**
 * Request payload containing the unsorted array of integers to sort.
 */
public class SortRequest {

    private List<Integer> array;

    public SortRequest() {
    }

    public SortRequest(List<Integer> array) {
        this.array = array;
    }

    public List<Integer> getArray() {
        return array;
    }

    public void setArray(List<Integer> array) {
        this.array = array;
    }
}
