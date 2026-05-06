package com.autodoc.controller;

import com.autodoc.dto.generation.GenerationHistoryResponse;
import com.autodoc.service.GenerationService;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/generations")
@RequiredArgsConstructor
public class GenerationController {

    private final GenerationService generationService;

    @GetMapping("/readme/{readmeId}")
    public ResponseEntity<List<GenerationHistoryResponse>> history(@PathVariable Long readmeId) {
        return ResponseEntity.ok(generationService.historyForReadme(readmeId, 1L));
    }
}
