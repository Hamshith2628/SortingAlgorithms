(() => {
    "use strict";

    const ALGORITHM_META = {
        bubble: { label: "Bubble Sort", time: "O(n²)", space: "O(1)" },
        selection: { label: "Selection Sort", time: "O(n²)", space: "O(1)" },
        insertion: { label: "Insertion Sort", time: "O(n²)", space: "O(1)" },
        merge: { label: "Merge Sort", time: "O(n log n)", space: "O(n)" },
        quick: { label: "Quick Sort", time: "O(n log n)", space: "O(log n)" }
    };

    const JAVA_REFERENCE = {
        bubble: {
            formula: "Repeatedly compare adjacent pairs (arr[j], arr[j + 1]) and swap if out of order. After pass i, the largest remaining element settles at index n - 1 - i. Comparisons: at most n(n - 1) / 2.",
            best: "O(n)",
            avg: "O(n²)",
            worst: "O(n²)",
            space: "O(1)",
            stable: "Yes",
            code: `public static void bubbleSort(int[] arr) {
    int n = arr.length;
    for (int i = 0; i < n - 1; i++) {
        boolean swapped = false;
        for (int j = 0; j < n - 1 - i; j++) {
            if (arr[j] > arr[j + 1]) {
                int temp = arr[j];
                arr[j] = arr[j + 1];
                arr[j + 1] = temp;
                swapped = true;
            }
        }
        if (!swapped) break; // Already sorted
    }
}`
        },
        selection: {
            formula: "At each position i, scan arr[i + 1 .. n - 1] to find minIdx such that arr[minIdx] is minimal, then swap arr[i] with arr[minIdx]. Comparisons: always n(n - 1) / 2; swaps: at most n - 1.",
            best: "O(n²)",
            avg: "O(n²)",
            worst: "O(n²)",
            space: "O(1)",
            stable: "No",
            code: `public static void selectionSort(int[] arr) {
    int n = arr.length;
    for (int i = 0; i < n - 1; i++) {
        int minIdx = i;
        for (int j = i + 1; j < n; j++) {
            if (arr[j] < arr[minIdx]) {
                minIdx = j;
            }
        }
        if (minIdx != i) {
            int temp = arr[i];
            arr[i] = arr[minIdx];
            arr[minIdx] = temp;
        }
    }
}`
        },
        insertion: {
            formula: "Maintain sorted prefix arr[0 .. i - 1]. Take key = arr[i] and shift elements arr[j] > key one position right (arr[j + 1] = arr[j]), then insert key at j + 1. Very fast on nearly-sorted arrays.",
            best: "O(n)",
            avg: "O(n²)",
            worst: "O(n²)",
            space: "O(1)",
            stable: "Yes",
            code: `public static void insertionSort(int[] arr) {
    for (int i = 1; i < arr.length; i++) {
        int key = arr[i];
        int j = i - 1;
        while (j >= 0 && arr[j] > key) {
            arr[j + 1] = arr[j];
            j--;
        }
        arr[j + 1] = key;
    }
}`
        },
        merge: {
            formula: "Divide-and-conquer recurrence: T(n) = 2T(n / 2) + O(n). Recursively split [left .. right] at mid = left + (right - left) / 2, then merge both sorted halves into arr using temporary left/right buffers.",
            best: "O(n log n)",
            avg: "O(n log n)",
            worst: "O(n log n)",
            space: "O(n)",
            stable: "Yes",
            code: `public static void mergeSort(int[] arr, int left, int right) {
    if (left >= right) return;
    int mid = left + (right - left) / 2;
    mergeSort(arr, left, mid);
    mergeSort(arr, mid + 1, right);
    merge(arr, left, mid, right);
}

private static void merge(int[] arr, int left, int mid, int right) {
    int[] leftArr = Arrays.copyOfRange(arr, left, mid + 1);
    int[] rightArr = Arrays.copyOfRange(arr, mid + 1, right + 1);
    int i = 0, j = 0, k = left;
    while (i < leftArr.length && j < rightArr.length) {
        arr[k++] = (leftArr[i] <= rightArr[j]) ? leftArr[i++] : rightArr[j++];
    }
    while (i < leftArr.length) arr[k++] = leftArr[i++];
    while (j < rightArr.length) arr[k++] = rightArr[j++];
}`
        },
        quick: {
            formula: "Divide-and-conquer around a pivot: T(n) = T(k) + T(n - k - 1) + O(n). Partition places elements <= pivot on the left and > pivot on the right, fixing the pivot at its final index pi.",
            best: "O(n log n)",
            avg: "O(n log n)",
            worst: "O(n²)",
            space: "O(log n)",
            stable: "No",
            code: `public static void quickSort(int[] arr, int low, int high) {
    if (low >= high) return;
    int pi = partition(arr, low, high);
    quickSort(arr, low, pi - 1);
    quickSort(arr, pi + 1, high);
}

private static int partition(int[] arr, int low, int high) {
    int pivot = arr[high];
    int i = low - 1;
    for (int j = low; j < high; j++) {
        if (arr[j] <= pivot) {
            i++;
            int temp = arr[i]; arr[i] = arr[j]; arr[j] = temp;
        }
    }
    int temp = arr[i + 1]; arr[i + 1] = arr[high]; arr[high] = temp;
    return i + 1;
}`
        }
    };

    const elements = {
        algorithmSelect: document.getElementById("algorithm-select"),
        sizeSlider: document.getElementById("size-slider"),
        sizeValue: document.getElementById("size-value"),
        speedSlider: document.getElementById("speed-slider"),
        speedValue: document.getElementById("speed-value"),
        generateBtn: document.getElementById("generate-btn"),
        startBtn: document.getElementById("start-btn"),
        pauseBtn: document.getElementById("pause-btn"),
        stepBtn: document.getElementById("step-btn"),
        resetBtn: document.getElementById("reset-btn"),
        customArrayInput: document.getElementById("custom-array-input"),
        applyArrayBtn: document.getElementById("apply-array-btn"),
        statusIndicator: document.getElementById("status-indicator"),
        errorBanner: document.getElementById("error-banner"),
        comparisonsValue: document.getElementById("comparisons-value"),
        swapsValue: document.getElementById("swaps-value"),
        timeComplexityValue: document.getElementById("time-complexity-value"),
        spaceComplexityValue: document.getElementById("space-complexity-value"),
        apiLatencyValue: document.getElementById("api-latency-value"),
        barsContainer: document.getElementById("bars-container"),
        refTabs: Array.from(document.querySelectorAll(".ref-tab")),
        formulaText: document.getElementById("formula-text"),
        refBest: document.getElementById("ref-best"),
        refAvg: document.getElementById("ref-avg"),
        refWorst: document.getElementById("ref-worst"),
        refSpace: document.getElementById("ref-space"),
        refStable: document.getElementById("ref-stable"),
        javaCodeBlock: document.getElementById("java-code-block"),
        copyCodeBtn: document.getElementById("copy-code-btn")
    };

    const state = {
        initialArray: [],
        steps: [],
        currentStepIndex: -1,
        playbackStatus: "idle", // "idle" | "playing" | "paused" | "completed" | "loading"
        playbackRunId: 0,
        activeTimeoutId: null,
        activeSleepResolver: null,
        selectedReferenceAlgo: "bubble"
    };

    function randomInt(min, max) {
        return Math.floor(Math.random() * (max - min + 1)) + min;
    }

    function generateRandomArray(size) {
        const arr = [];
        for (let i = 0; i < size; i++) {
            arr.push(randomInt(10, 100));
        }
        return arr;
    }

    function showError(message) {
        if (!message) {
            elements.errorBanner.hidden = true;
            elements.errorBanner.textContent = "";
            return;
        }
        elements.errorBanner.textContent = message;
        elements.errorBanner.hidden = false;
    }

    function updateComplexityCards() {
        const meta = ALGORITHM_META[elements.algorithmSelect.value];
        if (!meta) return;
        elements.timeComplexityValue.textContent = meta.time;
        elements.spaceComplexityValue.textContent = meta.space;
    }

    function renderJavaReference(algoKey) {
        const ref = JAVA_REFERENCE[algoKey];
        if (!ref) return;
        state.selectedReferenceAlgo = algoKey;

        for (const tab of elements.refTabs) {
            const isActive = tab.dataset.algo === algoKey;
            tab.classList.toggle("active", isActive);
            tab.setAttribute("aria-selected", String(isActive));
        }

        elements.formulaText.textContent = ref.formula;
        elements.refBest.textContent = `Best: ${ref.best}`;
        elements.refAvg.textContent = `Average: ${ref.avg}`;
        elements.refWorst.textContent = `Worst: ${ref.worst}`;
        elements.refSpace.textContent = `Space: ${ref.space}`;
        elements.refStable.textContent = `Stable: ${ref.stable}`;
        elements.javaCodeBlock.textContent = ref.code;
    }

    function describeStepAction(step) {
        if (!step) return "";
        const indices = Array.isArray(step.activeIndices) ? step.activeIndices : [];
        if (step.action === "compare" && indices.length >= 2) {
            return `Comparing [${indices[0]}] & [${indices[1]}]`;
        }
        if (step.action === "swap" && indices.length >= 2) {
            return `Swapping [${indices[0]}] & [${indices[1]}]`;
        }
        if (step.action === "overwrite" && indices.length >= 1) {
            return `Writing index [${indices[0]}]`;
        }
        if (step.action === "sorted") {
            return "All elements sorted";
        }
        return "";
    }

    function updateStatusPill() {
        const pill = elements.statusIndicator;
        pill.className = "status-pill";
        const currentStep = state.currentStepIndex >= 0 ? state.steps[state.currentStepIndex] : null;
        const actionDetail = describeStepAction(currentStep);
        const suffix = actionDetail ? ` • ${actionDetail}` : "";

        if (state.playbackStatus === "idle") {
            pill.classList.add("status-ready");
            pill.textContent = "Ready";
        } else if (state.playbackStatus === "loading") {
            pill.classList.add("status-playing");
            pill.textContent = "Fetching steps...";
        } else if (state.playbackStatus === "playing") {
            pill.classList.add("status-playing");
            pill.textContent = `Sorting... Step ${state.currentStepIndex + 1} / ${state.steps.length}${suffix}`;
        } else if (state.playbackStatus === "paused") {
            pill.classList.add("status-paused");
            pill.textContent = `Paused (Step ${state.currentStepIndex + 1} / ${state.steps.length}${suffix})`;
        } else if (state.playbackStatus === "completed") {
            pill.classList.add("status-completed");
            pill.textContent = "Completed";
        }
    }

    function updateControlsState() {
        const isPlaying = state.playbackStatus === "playing" || state.playbackStatus === "loading";
        const isPaused = state.playbackStatus === "paused";
        const hasMoreSteps = state.currentStepIndex < state.steps.length - 1;

        elements.generateBtn.disabled = isPlaying;
        elements.sizeSlider.disabled = isPlaying;
        elements.algorithmSelect.disabled = isPlaying;
        elements.customArrayInput.disabled = isPlaying;
        elements.applyArrayBtn.disabled = isPlaying;

        elements.startBtn.disabled = isPlaying;
        elements.startBtn.textContent = isPaused ? "Resume" : "Start";

        elements.pauseBtn.disabled = state.playbackStatus !== "playing";
        elements.stepBtn.disabled = !(isPaused && hasMoreSteps);
        elements.resetBtn.disabled = state.playbackStatus === "loading";
    }

    function computeHeightPercent(value, minVal, maxVal) {
        if (minVal < 0) {
            const shiftedVal = value - minVal + 1;
            const shiftedMax = maxVal - minVal + 1;
            return Math.max((shiftedVal / shiftedMax) * 100, 5);
        }
        const safeMax = Math.max(maxVal, 1);
        return Math.max((value / safeMax) * 100, 4);
    }

    function renderBars(array, activeIndices = [], sortedIndices = [], action = "") {
        const showLabels = array.length <= 30;
        const activeSet = new Set(activeIndices);
        const sortedSet = new Set(sortedIndices);
        const minVal = Math.min(...array);
        const maxVal = Math.max(...array);
        const canReuseBars = elements.barsContainer.children.length === array.length;

        if (!canReuseBars) {
            const fragment = document.createDocumentFragment();
            for (let i = 0; i < array.length; i++) {
                const bar = document.createElement("div");
                bar.className = "bar";
                if (showLabels) {
                    const label = document.createElement("span");
                    label.className = "bar-label";
                    bar.appendChild(label);
                }
                fragment.appendChild(bar);
            }
            elements.barsContainer.innerHTML = "";
            elements.barsContainer.appendChild(fragment);
        }

        const bars = elements.barsContainer.children;
        for (let i = 0; i < array.length; i++) {
            const value = array[i];
            const bar = bars[i];
            const heightPercent = computeHeightPercent(value, minVal, maxVal);
            bar.style.height = `${heightPercent}%`;

            let stateClass = "bar";
            if (sortedSet.has(i)) {
                stateClass = "bar bar-sorted";
            } else if (activeSet.has(i)) {
                if (action === "compare") {
                    stateClass = "bar bar-comparing";
                } else if (action === "swap" || action === "overwrite") {
                    stateClass = "bar bar-swapping";
                }
            }
            bar.className = stateClass;

            if (showLabels) {
                let label = bar.firstElementChild;
                if (!label) {
                    label = document.createElement("span");
                    label.className = "bar-label";
                    bar.appendChild(label);
                }
                label.textContent = String(value);
            } else if (bar.firstElementChild) {
                bar.innerHTML = "";
            }
        }
    }

    function applyStep(stepIndex) {
        const step = state.steps[stepIndex];
        if (!step) return;

        state.currentStepIndex = stepIndex;
        renderBars(step.array, step.activeIndices, step.sortedIndices, step.action);
        elements.comparisonsValue.textContent = String(step.comparisons);
        elements.swapsValue.textContent = String(step.swaps);
        updateStatusPill();
    }

    function cancelPendingSleep() {
        if (state.activeTimeoutId !== null) {
            clearTimeout(state.activeTimeoutId);
            state.activeTimeoutId = null;
        }
        if (state.activeSleepResolver) {
            const resolve = state.activeSleepResolver;
            state.activeSleepResolver = null;
            resolve(false);
        }
    }

    function interruptibleDelay(runId) {
        const delayMs = Number(elements.speedSlider.value);
        return new Promise((resolve) => {
            state.activeSleepResolver = resolve;
            state.activeTimeoutId = setTimeout(() => {
                state.activeTimeoutId = null;
                state.activeSleepResolver = null;
                resolve(state.playbackRunId === runId && state.playbackStatus === "playing");
            }, delayMs);
        });
    }

    async function runPlaybackLoop() {
        const runId = ++state.playbackRunId;
        state.playbackStatus = "playing";
        updateControlsState();
        updateStatusPill();

        while (
            state.playbackRunId === runId &&
            state.playbackStatus === "playing" &&
            state.currentStepIndex < state.steps.length - 1
        ) {
            applyStep(state.currentStepIndex + 1);

            if (state.currentStepIndex >= state.steps.length - 1) {
                state.playbackStatus = "completed";
                updateStatusPill();
                updateControlsState();
                return;
            }

            const shouldContinue = await interruptibleDelay(runId);
            if (!shouldContinue) {
                return;
            }
        }

        if (state.playbackRunId === runId && state.currentStepIndex >= state.steps.length - 1) {
            state.playbackStatus = "completed";
            updateStatusPill();
            updateControlsState();
        }
    }

    async function fetchAndStartSort() {
        showError("");
        const algorithm = elements.algorithmSelect.value;
        state.playbackStatus = "loading";
        updateControlsState();
        updateStatusPill();

        const startTime = performance.now();
        try {
            const response = await fetch(`/api/sort/${encodeURIComponent(algorithm)}`, {
                method: "POST",
                headers: { "Content-Type": "application/json" },
                body: JSON.stringify({ array: state.initialArray })
            });

            const elapsedMs = Math.max(1, Math.round(performance.now() - startTime));
            const payload = await response.json();

            if (!response.ok) {
                throw new Error(payload.error || `Request failed with status ${response.status}`);
            }

            elements.timeComplexityValue.textContent = payload.timeComplexity;
            elements.spaceComplexityValue.textContent = payload.spaceComplexity;
            elements.apiLatencyValue.textContent = `${elapsedMs} ms`;

            state.steps = Array.isArray(payload.steps) ? payload.steps : [];
            state.currentStepIndex = -1;

            if (state.steps.length === 0) {
                state.playbackStatus = "completed";
                updateStatusPill();
                updateControlsState();
                return;
            }

            await runPlaybackLoop();
        } catch (err) {
            state.playbackStatus = "idle";
            updateStatusPill();
            updateControlsState();
            showError(err.message || "Failed to sort array.");
        }
    }

    function resetToInitialArray() {
        state.playbackRunId++;
        cancelPendingSleep();
        showError("");
        state.steps = [];
        state.currentStepIndex = -1;
        state.playbackStatus = "idle";
        elements.comparisonsValue.textContent = "0";
        elements.swapsValue.textContent = "0";
        renderBars(state.initialArray);
        updateStatusPill();
        updateControlsState();
    }

    function initializeNewArray() {
        const size = Number(elements.sizeSlider.value);
        elements.sizeValue.textContent = String(size);
        state.initialArray = generateRandomArray(size);
        elements.customArrayInput.value = state.initialArray.join(", ");
        elements.apiLatencyValue.textContent = "— ms";
        resetToInitialArray();
    }

    function parseAndApplyCustomArray() {
        const raw = elements.customArrayInput.value.trim();
        if (!raw) {
            showError("Please enter between 5 and 150 integers (comma or space separated).");
            return;
        }

        const tokens = raw.split(/[\s,]+/).filter(Boolean);
        if (tokens.length < 5 || tokens.length > 150) {
            showError(`Array must contain between 5 and 150 numbers (received ${tokens.length}).`);
            return;
        }

        const parsed = [];
        for (const token of tokens) {
            if (!/^-?\d+$/.test(token)) {
                showError(`Invalid integer value: "${token}". Enter whole numbers separated by commas or spaces.`);
                return;
            }
            const num = Number(token);
            if (!Number.isSafeInteger(num) || num < -10000 || num > 10000) {
                showError(`Integer "${token}" is out of allowed range (-10000 to 10000).`);
                return;
            }
            parsed.push(num);
        }

        state.initialArray = parsed;
        elements.sizeSlider.value = String(parsed.length);
        elements.sizeValue.textContent = String(parsed.length);
        elements.customArrayInput.value = parsed.join(", ");
        elements.apiLatencyValue.textContent = "— ms";
        resetToInitialArray();
    }

    // Event Listeners
    elements.sizeSlider.addEventListener("input", () => {
        initializeNewArray();
    });

    elements.speedSlider.addEventListener("input", () => {
        elements.speedValue.textContent = `${elements.speedSlider.value}ms`;
    });

    elements.algorithmSelect.addEventListener("change", () => {
        updateComplexityCards();
        renderJavaReference(elements.algorithmSelect.value);
        elements.apiLatencyValue.textContent = "— ms";
        resetToInitialArray();
    });

    elements.generateBtn.addEventListener("click", () => {
        initializeNewArray();
    });

    elements.applyArrayBtn.addEventListener("click", () => {
        parseAndApplyCustomArray();
    });

    elements.customArrayInput.addEventListener("keydown", (event) => {
        if (event.key === "Enter") {
            event.preventDefault();
            parseAndApplyCustomArray();
        }
    });

    elements.startBtn.addEventListener("click", () => {
        if (state.playbackStatus === "paused") {
            runPlaybackLoop();
            return;
        }
        if (state.playbackStatus === "completed") {
            resetToInitialArray();
        }
        fetchAndStartSort();
    });

    elements.pauseBtn.addEventListener("click", () => {
        if (state.playbackStatus !== "playing") return;
        state.playbackRunId++;
        cancelPendingSleep();
        state.playbackStatus = "paused";
        updateStatusPill();
        updateControlsState();
    });

    elements.stepBtn.addEventListener("click", () => {
        if (state.playbackStatus !== "paused") return;
        if (state.currentStepIndex < state.steps.length - 1) {
            applyStep(state.currentStepIndex + 1);
            if (state.currentStepIndex >= state.steps.length - 1) {
                state.playbackStatus = "completed";
            }
            updateStatusPill();
            updateControlsState();
        }
    });

    elements.resetBtn.addEventListener("click", () => {
        resetToInitialArray();
    });

    for (const tab of elements.refTabs) {
        tab.addEventListener("click", () => {
            renderJavaReference(tab.dataset.algo);
        });
    }

    elements.copyCodeBtn.addEventListener("click", async () => {
        const code = JAVA_REFERENCE[state.selectedReferenceAlgo]?.code || "";
        if (!code) return;
        try {
            await navigator.clipboard.writeText(code);
            elements.copyCodeBtn.textContent = "Copied!";
            setTimeout(() => {
                elements.copyCodeBtn.textContent = "Copy Java Code";
            }, 1500);
        } catch {
            showError("Could not copy to clipboard in this browser context.");
        }
    });

    // Initial Boot
    elements.speedValue.textContent = `${elements.speedSlider.value}ms`;
    updateComplexityCards();
    renderJavaReference(elements.algorithmSelect.value);
    initializeNewArray();
})();
