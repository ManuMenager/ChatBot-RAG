package ar.edu.unq.epersgeist.controller;

import ar.edu.unq.epersgeist.controller.DTOs.request.IndexarRequest;
import ar.edu.unq.epersgeist.servicios.ia.EmbeddingService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/conocimiento")
public class EmbeddingController {

    private final EmbeddingService embeddingService;

    public EmbeddingController(EmbeddingService embeddingService) {
        this.embeddingService = embeddingService;
    }

    @PostMapping("/indexar")
    public ResponseEntity<Void> indexar(@RequestBody IndexarRequest request) {
        embeddingService.indexar(request.texto(), request.metadata());
        return ResponseEntity.ok().build();
    }
}