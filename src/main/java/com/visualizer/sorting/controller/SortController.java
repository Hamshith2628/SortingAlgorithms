package com.visualizer.sorting.controller;

import com.visualizer.sorting.model.SortRequest;
import com.visualizer.sorting.model.SortResponse;
import com.visualizer.sorting.service.SortingService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

/**
 * REST API controller for executing sorting algorithms and returning step-by-step snapshots.
 */
@RestController
@RequestMapping("/api/sort")
public class SortController {

    private final SortingService sortingService;

    public SortController(SortingService sortingService) {
        this.sortingService = sortingService;
    }

    @PostMapping("/{algorithm}")
    public ResponseEntity<?> sort(
            @PathVariable String algorithm,
            @RequestBody(required = false) SortRequest request
    ) {
        if (!sortingService.isSupportedAlgorithm(algorithm)) {
            return ResponseEntity.badRequest().body(Map.of(
                    "error",
                    "Invalid algorithm '" + algorithm + "'. Supported algorithms: bubble, selection, insertion, merge, quick."
            ));
        }

        if (request == null || request.getArray() == null) {
            return ResponseEntity.badRequest().body(Map.of(
                    "error",
                    "Request body must contain a non-null 'array' field."
            ));
        }

        List<Integer> array = request.getArray();
        if (array.size() < 5 || array.size() > 150) {
            return ResponseEntity.badRequest().body(Map.of(
                    "error",
                    "Array size must be between 5 and 150 (received " + array.size() + ")."
            ));
        }

        for (int i = 0; i < array.size(); i++) {
            if (array.get(i) == null) {
                return ResponseEntity.badRequest().body(Map.of(
                        "error",
                        "Array must not contain null values (null found at index " + i + ")."
                ));
            }
        }

        SortResponse response = sortingService.sort(algorithm, array);
        return ResponseEntity.ok(response);
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<Map<String, String>> handleInvalidJson(HttpMessageNotReadableException ex) {
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(Map.of(
                "error",
                "Invalid JSON request body. Expected {\"array\": [int, ...]}."
        ));
    }
}
