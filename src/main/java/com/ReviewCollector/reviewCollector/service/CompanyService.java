package com.ReviewCollector.reviewCollector.service;

import com.ReviewCollector.reviewCollector.model.Company;
import com.ReviewCollector.reviewCollector.repository.CompanyRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class CompanyService {

    private final CompanyRepository repository;

    public Company addCompany(Company company) {
        return repository.save(company);
    }

    public List<Company> getAllCompanies() {
        return repository.findAll();
    }

    public Optional<Company> getCompanyById(Long id) {
        return repository.findById(id);
    }

    public void deleteCompany(Long id) {
        repository.deleteById(id);
    }
}
