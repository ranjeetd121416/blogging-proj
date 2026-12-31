package com.ranjeet.blogging_proj.Controller;

import com.ranjeet.blogging_proj.Service.BlogService;
import com.ranjeet.blogging_proj.dto.BlogRequestDTO;
import com.ranjeet.blogging_proj.dto.BlogResponseDTO;
import com.ranjeet.blogging_proj.dto.UpdateBlogRequestDTO;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.*;

@RestController
@RequestMapping("/api/blogs")
@RequiredArgsConstructor
public class BlogController {
    private final BlogService blogService;

    @PostMapping
    public ResponseEntity<BlogResponseDTO> createBlog(
            @Valid @RequestBody BlogRequestDTO request
    ){
        BlogResponseDTO response =blogService.createBlog(request);

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(response);
    }

    @GetMapping("/search")
    public ResponseEntity<List<BlogResponseDTO>> searchBlogsByAuthor(
            @RequestParam("author") String author){

        List<BlogResponseDTO> blogs = blogService
                .searchBlogsByAuthor(author);
        return ResponseEntity.ok(blogs);
    }

    @GetMapping("/{id}")
    public ResponseEntity<BlogResponseDTO> getBlogById(@PathVariable Long id){

        BlogResponseDTO response = blogService.getBlogById(id);
        return ResponseEntity.ok(response);
    }

    @PutMapping("/{id}")
    public ResponseEntity<BlogResponseDTO> updateBlog(
            @PathVariable("id") Long id,
            @Valid @RequestBody UpdateBlogRequestDTO request ){
        BlogResponseDTO response =
                blogService.updateBlog(id,request);

        return ResponseEntity.ok(response);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteBlog(
            @PathVariable("id") Long id){
        blogService.deleteBlog(id);

        return ResponseEntity.noContent().build();
    }
}
