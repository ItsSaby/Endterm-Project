package com.example.restapi.controller;

import com.example.restapi.entity.ContentEntity;
import com.example.restapi.repository.ContentRepository;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/content")
@CrossOrigin(origins = "*")
public class ContentController {
    private final ContentRepository repository;

    public ContentController(ContentRepository repository) {
        this.repository = repository;
    }

    @GetMapping
    public List<ContentEntity> getAll() { return repository.findAll(); }

    @GetMapping("/author/{name}")
    public List<ContentEntity> getByAuthor(@PathVariable String name) {
        return repository.findByAuthor(name);
    }

    @PostMapping
    public ContentEntity create(@RequestBody ContentEntity data) {
        return repository.save(data);
    }

    @DeleteMapping("/{id}")
    public void delete(@PathVariable Long id) { repository.deleteById(id); }

    @PatchMapping("/{id}/like")
    public ContentEntity likeContent(@PathVariable Long id) {
        ContentEntity entity = repository.findById(id).orElseThrow();
        entity.setLikes(entity.getLikes() + 1);
        return repository.save(entity);
    }

}