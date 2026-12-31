package com.ranjeet.blogging_proj.Controller;

import com.ranjeet.blogging_proj.Service.BlogService;
import com.ranjeet.blogging_proj.dto.BlogRequestDTO;
import com.ranjeet.blogging_proj.dto.BlogResponseDTO;
import com.ranjeet.blogging_proj.dto.PageResponseDTO;
import com.ranjeet.blogging_proj.dto.UpdateBlogRequestDTO;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;

@RestController
@RequestMapping("/api/blogs")
@RequiredArgsConstructor
public class BlogController {
    private final BlogService blogService;

    @PostMapping
    public ResponseEntity<BlogResponseDTO> createBlog(
            @Valid @RequestBody BlogRequestDTO request, Principal principal) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(blogService.createBlog(request, principal.getName()));
    }

    @GetMapping
    public ResponseEntity<PageResponseDTO<BlogResponseDTO>> getBlogs(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        return ResponseEntity.ok(blogService.getBlogs(page, size));
    }

    @GetMapping("/search")
    public ResponseEntity<PageResponseDTO<BlogResponseDTO>> searchBlogsByAuthor(
            @RequestParam("author") String author,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        return ResponseEntity.ok(blogService.searchBlogsByAuthor(author, page, size));
    }

    @GetMapping("/{id}")
    public ResponseEntity<BlogResponseDTO> getBlogById(@PathVariable Long id) {
        return ResponseEntity.ok(blogService.getBlogById(id));
    }

    @PutMapping("/{id}")
    public ResponseEntity<BlogResponseDTO> updateBlog(
            @PathVariable Long id, @Valid @RequestBody UpdateBlogRequestDTO request,
            Principal principal) {
        return ResponseEntity.ok(blogService.updateBlog(id, request, principal.getName()));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteBlog(@PathVariable Long id, Principal principal) {
        blogService.deleteBlog(id, principal.getName());
        return ResponseEntity.noContent().build();
    }
}
