package com.ReviewCollector.reviewCollector.service;

import com.ReviewCollector.reviewCollector.model.Sector;
import com.ReviewCollector.reviewCollector.repository.SectorRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class SectorService {

    private final SectorRepository repository;

    public Sector addSector(Sector sector) {
        return repository.save(sector);
    }

    public List<Sector> getAllSectors() {
        return repository.findAll();
    }

    public void deleteSector(Long id) {
        repository.deleteById(id);
    }
}
