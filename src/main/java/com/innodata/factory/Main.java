package com.innodata.factory;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class Main {

    public static class TaskPackage {
        String taskId;
        String category;
        String difficulty;
        String baseRepoVersion;
        String featureRequirement;
        String referencePatch;
        String featureTestCode;
        String regressionTestCode;

        public TaskPackage(String taskId, String category, String difficulty, String baseRepoVersion,
                           String featureRequirement, String referencePatch,
                           String featureTestCode, String regressionTestCode) {
            this.taskId = taskId;
            this.category = category;
            this.difficulty = difficulty;
            this.baseRepoVersion = baseRepoVersion;
            this.featureRequirement = featureRequirement;
            this.referencePatch = referencePatch;
            this.featureTestCode = featureTestCode;
            this.regressionTestCode = regressionTestCode;
        }

        public String toJson() {
            return "{\n" +
                   "  \"task_id\": \"" + taskId + "\",\n" +
                   "  \"category\": \"" + category + "\",\n" +
                   "  \"difficulty\": \"" + difficulty + "\",\n" +
                   "  \"base_repository_version\": \"" + baseRepoVersion + "\",\n" +
                   "  \"feature_requirement\": \"" + escapeJson(featureRequirement) + "\",\n" +
                   "  \"reference_patch\": \"" + escapeJson(referencePatch) + "\",\n" +
                   "  \"feature_tests\": \"" + escapeJson(featureTestCode) + "\",\n" +
                   "  \"regression_tests\": \"" + escapeJson(regressionTestCode) + "\",\n" +
                   "  \"generated_at\": \"" + LocalDateTime.now() + "\"\n" +
                   "}";
        }

        private String escapeJson(String text) {
            return text.replace("\\", "\\\\").replace("\"", "\\\"").replace("\n", "\\n");
        }
    }

    public static class TokenBucketLimiter {
        private final int capacity;
        private final double refillTokensPerMillis;
        private final Map<String, Double> clientTokens = new HashMap<>();
        private final Map<String, Long> lastRefillTime = new HashMap<>();

        public TokenBucketLimiter(int capacity, double tokensPerSecond) {
            if (capacity <= 0 || tokensPerSecond <= 0) {
                throw new IllegalArgumentException("Capacity and refill rate must be positive");
            }
            this.capacity = capacity;
            this.refillTokensPerMillis = tokensPerSecond / 1000.0;
        }

        public synchronized boolean allowRequest(String clientId, long currentTimeMillis) {
            if (clientId == null || clientId.isEmpty()) {
                throw new IllegalArgumentException("Client ID cannot be empty");
            }
            double tokens = clientTokens.getOrDefault(clientId, (double) capacity);
            long lastTime = lastRefillTime.getOrDefault(clientId, currentTimeMillis);

            if (currentTimeMillis > lastTime) {
                double refilled = (currentTimeMillis - lastTime) * refillTokensPerMillis;
                tokens = Math.min(capacity, tokens + refilled);
            }
            lastRefillTime.put(clientId, currentTimeMillis);

            if (tokens >= 1.0) {
                clientTokens.put(clientId, tokens - 1.0);
                return true;
            }
            clientTokens.put(clientId, tokens);
            return false;
        }
    } public static double calculateDiscountedPrice(double price, String promoCode) {
        if (price < 0) throw new IllegalArgumentException("Price cannot be negative");
        if ("HACK20".equalsIgnoreCase(promoCode)) return price * 0.80;
        return price;
    }

    public static String sanitizeUsername(String username) {
        if (username == null) return "";
        return username.trim().replaceAll("[^a-zA-Z0-9_]", "");
    }

    public static double calculateTax(double price) {
        return price * 0.18;
    }

    public static List<TaskPackage> generateTaskSuite() {
        List<TaskPackage> tasks = new ArrayList<>();

        tasks.add(new TaskPackage("TASK-001", "Distributed Systems / API Gateway", "HARD",
            "v1.0.0-commit-8a9f2d",
            "Implement a thread-safe per-client TokenBucketLimiter with fractional time-based refill, capacity clamping, and invalid input validation.",
            "--- a/src/main/java/com/innodata/factory/Main.java\n+++ b/src/main/java/com/innodata/factory/Main.java\n+ public class TokenBucketLimiter { ... }",
            "testHardFeature_TokenBucketRefillAndCap()",
            "testRegression_ExistingTaxEngine()"));

        tasks.add(new TaskPackage("TASK-002", "E-Commerce Pricing", "MEDIUM",
            "v1.0.0-commit-8a9f2d",
            "Add case-insensitive promo code 'HACK20' for 20% discount while rejecting negative prices and preserving 18% GST calculation.",
            "--- a/src/main/java/com/innodata/factory/Main.java\n+++ b/src/main/java/com/innodata/factory/Main.java\n+ public static double calculateDiscountedPrice(...) { ... }",
            "testFeature1_DiscountCalculation()",
            "testRegression_ExistingTaxEngine()"));

        tasks.add(new TaskPackage("TASK-003", "Security & Input Sanitization", "MEDIUM",
            "v1.0.0-commit-8a9f2d",
            "Sanitize user handles by trimming whitespace and removing non-alphanumeric characters except underscores, safely handling null inputs.",
            "--- a/src/main/java/com/innodata/factory/Main.java\n+++ b/src/main/java/com/innodata/factory/Main.java\n+ public static String sanitizeUsername(...) { ... }",
            "testFeature3_UsernameSanitization()",
            "testRegression_ExistingTaxEngine()"));

        return tasks;
    }

    public static void exportTasks(List<TaskPackage> tasks, String folderName) throws IOException {
        File outputDir = new File(folderName);
        if (!outputDir.exists()) outputDir.mkdirs();

        for (TaskPackage task : tasks) {
            File jsonFile = new File(outputDir, task.taskId.toLowerCase().replace("-", "_") + ".json");
            try (FileWriter writer = new FileWriter(jsonFile)) {
                writer.write(task.toJson());
            }
            File patchFile = new File(outputDir, task.taskId.toLowerCase().replace("-", "_") + ".patch");
            try (FileWriter writer = new FileWriter(patchFile)) {
                writer.write(task.referencePatch);
            }
            System.out.println("[GENERATED] " + jsonFile.getPath() + " + .patch (" + task.difficulty + ")");
        }
    }

    public static void main(String[] args) {
        System.out.println("=== Innodata AI Hackathon: Coding Task Factory v3.0 (Benchmark Edition) ===");
        try {
            List<TaskPackage> suite = generateTaskSuite();
            exportTasks(suite, "generated_tasks");
            System.out.println("[SUCCESS] Exported " + suite.size() + " Task Packages with Git Diff Patches.");
        } catch (IOException e) {
            System.out.println("[ERROR] " + e.getMessage());
        }
    }
}