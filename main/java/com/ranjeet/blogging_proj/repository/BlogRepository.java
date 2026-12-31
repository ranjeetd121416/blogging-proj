package com.ranjeet.blogging_proj.repository;

import com.ranjeet.blogging_proj.entity.Blog;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDateTime;
import java.util.Optional;

public interface BlogRepository extends JpaRepository<Blog, Long> {

    @EntityGraph(attributePaths = "author")
    Page<Blog> findByExpiresAtAfter(LocalDateTime currentTime, Pageable pageable);

    @EntityGraph(attributePaths = "author")
    Optional<Blog> findByIdAndExpiresAtAfter(Long id, LocalDateTime currentTime);

    @EntityGraph(attributePaths = "author")
    Page<Blog> findByAuthor_NameContainingIgnoreCaseAndExpiresAtAfter(
            String name, LocalDateTime currentTime, Pageable pageable);

    long deleteByExpiresAtLessThanEqual(LocalDateTime currentTime);
}
