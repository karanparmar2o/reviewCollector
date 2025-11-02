package com.ReviewCollector.reviewCollector.controller;

import com.ReviewCollector.reviewCollector.model.Sector;
import com.ReviewCollector.reviewCollector.service.SectorService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/sectors")
@RequiredArgsConstructor
public class SectorController {

    private final SectorService service;

    @PostMapping
    public ResponseEntity<Sector> createSector(@RequestBody Sector sector) {
        return ResponseEntity.ok(service.addSector(sector));
    }

    @GetMapping
    public ResponseEntity<List<Sector>> listSectors() {
        return ResponseEntity.ok(service.getAllSectors());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteSector(@PathVariable Long id) {
        service.deleteSector(id);
        return ResponseEntity.noContent().build();
    }
}
