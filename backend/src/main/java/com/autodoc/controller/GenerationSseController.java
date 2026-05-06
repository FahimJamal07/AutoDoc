package com.autodoc.controller;

import com.autodoc.dto.readme.ReadmeGenerationRequest;
import com.autodoc.dto.readme.ReadmeGenerationResponse;
import com.autodoc.service.ReadmeGenerationService;
import jakarta.annotation.PreDestroy;
import java.io.IOException;
import java.time.Instant;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

/**
 * Controller that provides Server-Sent Events (SSE) for README generation progress.
 */
@RestController
@RequestMapping("/readmes")
@RequiredArgsConstructor
@Slf4j
public class GenerationSseController {

    private final ReadmeGenerationService generationService;

    private final java.util.Map<String, SseEmitter> emitters = new ConcurrentHashMap<>();
    private final java.util.Map<String, CompletableFuture<ReadmeGenerationResponse>> tasks = new ConcurrentHashMap<>();

    private final ScheduledExecutorService scheduler = Executors.newScheduledThreadPool(2);

    @PostMapping("/generate/task")
    public ResponseEntity<String> startGenerationTask(@RequestBody ReadmeGenerationRequest request) {
        String taskId = UUID.randomUUID().toString();
        log.info("Starting generation task {} for project {}", taskId, request.getProjectId());

        CompletableFuture<ReadmeGenerationResponse> future = generationService.generateReadmeAsync(request);
        tasks.put(taskId, future);

        // when done, send final event to any emitter
        future.whenComplete((resp, ex) -> {
            if (ex != null) {
                sendEvent(taskId, "error", ex.getMessage());
                sendEvent(taskId, "finished", "FAILED");
            } else {
                sendEvent(taskId, "result", resp);
                sendEvent(taskId, "finished", resp.getStatus());
            }
            // cleanup after short delay
            scheduler.schedule(() -> {
                emitters.remove(taskId);
                tasks.remove(taskId);
            }, 60, TimeUnit.SECONDS);
        });

        // emit staged progress ticks until complete
        scheduler.scheduleAtFixedRate(new Runnable() {
            private final String[] stages = new String[]{"queued", "analyzing", "generating", "finalizing"};
            private int idx = 0;

            @Override
            public void run() {
                CompletableFuture<ReadmeGenerationResponse> f = tasks.get(taskId);
                if (f == null || f.isDone()) {
                    // stop scheduling
                    return;
                }
                double progress = Math.min(1.0, (idx + 1) / (double) stages.length);
                sendEvent(taskId, "progress", Map.of(
                    "stage", stages[idx],
                    "progress", Math.round(progress * 100),
                    "timestamp", Instant.now().toString()
                ));
                idx = Math.min(idx + 1, stages.length - 1);
            }
        }, 0, 2, TimeUnit.SECONDS);

        return ResponseEntity.accepted().body(taskId);
    }

    @GetMapping("/generate/events/{taskId}")
    public SseEmitter streamEvents(@PathVariable String taskId) {
        SseEmitter emitter = new SseEmitter(0L); // no timeout
        emitters.put(taskId, emitter);

        emitter.onCompletion(() -> emitters.remove(taskId));
        emitter.onTimeout(() -> emitters.remove(taskId));
        emitter.onError((e) -> emitters.remove(taskId));

        // if there's an ongoing task we can send a baseline event
        CompletableFuture<ReadmeGenerationResponse> f = tasks.get(taskId);
        if (f != null) {
            sendEvent(taskId, "status", "running");
        } else {
            sendEvent(taskId, "status", "unknown or finished");
        }

        return emitter;
    }

    @DeleteMapping("/generate/{taskId}/cancel")
    public ResponseEntity<String> cancelTask(@PathVariable String taskId) {
        CompletableFuture<ReadmeGenerationResponse> f = tasks.get(taskId);
        if (f == null) return ResponseEntity.notFound().build();
        boolean cancelled = f.cancel(true);
        sendEvent(taskId, "cancelled", cancelled);
        return ResponseEntity.ok(cancelled ? "cancelled" : "unable to cancel");
    }

    @GetMapping("/generate/{taskId}/status")
    public ResponseEntity<String> getTaskStatus(@PathVariable String taskId) {
        CompletableFuture<ReadmeGenerationResponse> f = tasks.get(taskId);
        if (f == null) return ResponseEntity.ok("not_found");
        if (f.isCancelled()) return ResponseEntity.ok("cancelled");
        if (!f.isDone()) return ResponseEntity.ok("running");
        try {
            ReadmeGenerationResponse r = f.getNow(null);
            return ResponseEntity.ok(r == null ? "completed" : r.getStatus());
        } catch (Exception e) {
            return ResponseEntity.ok("error");
        }
    }

    private void sendEvent(String taskId, String event, Object data) {
        SseEmitter emitter = emitters.get(taskId);
        if (emitter == null) return;
        try {
            emitter.send(SseEmitter.event().name(event).data(data));
        } catch (IOException e) {
            log.warn("Failed to send SSE for task {}: {}", taskId, e.getMessage());
            emitters.remove(taskId);
        }
    }

    @PreDestroy
    public void shutdown() {
        scheduler.shutdownNow();
    }
}
