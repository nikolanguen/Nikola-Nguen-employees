# Employee Work-Pair Analyzer

A high-performance Java 21 Spring Boot application designed to identify pairs of employees who have worked together on common projects for the longest period of time.

## 🚀 Key Features

### 1. Algorithmic Efficiency (Sweep-Line Approach)
Instead of a standard $O(N^2)$ nested loop, this solution implements a **Sweep-Line style algorithm** ($O(N \log N)$). By sorting records by start date and maintaining an "active" deque of overlapping intervals, the application can handle massive datasets with minimal CPU cycles.

### 2. Modern Concurrency (Java 21 Virtual Threads)
The processing engine utilizes **Project Loom's Virtual Threads** (`newVirtualThreadPerTaskExecutor`). This allows the system to parallelize the computation of different projects concurrently without the overhead of platform thread context switching.

### 3. Memory-Safe Streaming
The CSV ingestion layer is built using **Lazy Java Streams** and `BufferedReader`. The file is never loaded entirely into RAM, allowing the application to process multi-gigabyte files with a constant memory footprint (approx. 8KB buffer).

### 4. Robust Data Parsing & Bonus Support
- **Flexible Date Support:** A multi-strategy `DateParser` handles various ISO and local date formats (e.g., `yyyy-MM-dd`, `dd/MM/yyyy`, `MM-dd-yyyy`).
- **NULL Handling:** Automatically treats `NULL` or empty values as `LocalDate.now()` per project requirements.
- **Resilient Ingestion:** Automatically skips CSV headers and handles leading/trailing spaces in data fields using efficient string trimming.

### 5. Efficient Caching
Uses **Caffeine Cache** integrated with **SHA-256 file hashing**. If the same file is uploaded multiple times, the result is served in sub-millisecond time, bypassing the entire calculation engine.

## 🛠️ Tech Stack
- **Java 21**
- **Spring Boot 3.x**
- **Caffeine Cache**
- **Lombok**
- **Bootstrap 5 & Vanilla JS** (UI Frontend)