package com.example.restapi.repository;

import com.example.restapi.entity.ContentEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface ContentRepository extends JpaRepository<ContentEntity, Long> {
    List<ContentEntity> findByAuthor(String author);
}