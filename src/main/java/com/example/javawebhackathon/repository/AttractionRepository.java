package com.example.javawebhackathon.repository;

import com.example.javawebhackathon.model.Attraction;
import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.List;
@Repository
public class AttractionRepository {
    private final List<Attraction> list = new ArrayList<>();
    private Long count = 1L;

    public List<Attraction> findAll(){
        return list;
    }
    public Attraction findById(Long id){
        return list.stream().filter(x -> x.getId().equals(id)).findFirst().orElse(null);
    }
    public void save(Attraction a){
        if(a.getId() == null){
            a.setId(count++);
            list.add(a);
        } else {
            Attraction old = findById(a.getId());
            if (old == null) {
                a.setId(count++);
                list.add(a);
                return;
            }
            old.setName(a.getName());
            old.setLocation(a.getLocation());
            old.setRating(a.getRating());
            old.setDescription(a.getDescription());
            old.setCoverImage(a.getCoverImage());
        }
    }
    public void delete(Long id){
        list.removeIf(x -> x.getId().equals(id));
    }
}
