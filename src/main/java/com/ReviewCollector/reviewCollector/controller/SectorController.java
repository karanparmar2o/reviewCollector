package com.ReviewCollector.reviewCollector.controller;

import com.ReviewCollector.reviewCollector.model.Sector;
import com.ReviewCollector.reviewCollector.service.SectorService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/sectors")
@RequiredArgsConstructor
public class SectorController {

    private final SectorService service;

    // Create new sector
    @PostMapping
    public ResponseEntity<Sector> createSector(@RequestBody Sector sector) {
        return ResponseEntity.ok(service.addSector(sector));
    }

    // Get all sectors
    @GetMapping
    public ResponseEntity<List<Sector>> listSectors() {
        return ResponseEntity.ok(service.getAllSectors());
    }

    // Get only sector names (for Flask use)
    @GetMapping("/names")
    public ResponseEntity<List<String>> getSectorNames() {
        List<String> names = service.getAllSectors()
                .stream()
                .map(Sector::getName)
                .collect(Collectors.toList());
        return ResponseEntity.ok(names);
    }

    // Delete sector by id
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteSector(@PathVariable Long id) {
        service.deleteSector(id);
        return ResponseEntity.noContent().build();
    }
}
