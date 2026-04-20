package com.example.javawebhackathon.service;

import com.example.javawebhackathon.model.Attraction;
import com.example.javawebhackathon.repository.AttractionRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class AttractionService {
    @Autowired
    private AttractionRepository repo;

    public List<Attraction> findAll() {
        return repo.findAll();
    }

    public Attraction findById(Long id) {
        return repo.findById(id);
    }

    public void save(Attraction attraction) {
        repo.save(attraction);
    }

    public void delete(Long id) {
        repo.delete(id);
    }

    public List<Attraction> search(String keyword) {
        if (keyword == null || keyword.trim().isEmpty()) {
            return repo.findAll();
        }

        String normalizedKeyword = keyword.toLowerCase();
        return repo.findAll().stream()
                .filter(attraction -> attraction.getName().toLowerCase().contains(normalizedKeyword)
                        || attraction.getLocation().toLowerCase().contains(normalizedKeyword))
                .toList();
    }
}
