package com.ranjeet.blogging_proj.Service;

import com.ranjeet.blogging_proj.dto.BlogRequestDTO;
import com.ranjeet.blogging_proj.dto.BlogResponseDTO;
import com.ranjeet.blogging_proj.dto.PageResponseDTO;
import com.ranjeet.blogging_proj.dto.UpdateBlogRequestDTO;
import com.ranjeet.blogging_proj.entity.Blog;
import com.ranjeet.blogging_proj.entity.User;
import com.ranjeet.blogging_proj.exception.ResourceNotFoundException;
import com.ranjeet.blogging_proj.repository.BlogRepository;
import com.ranjeet.blogging_proj.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class BlogService {
    private final BlogRepository blogRepository;
    private final UserRepository userRepository;

    @Transactional
    public BlogResponseDTO createBlog(BlogRequestDTO request, String authenticatedEmail) {
        User author = userRepository.findByEmail(authenticatedEmail)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED,
                        "Authenticated user not found"));

        // Never trust a client-provided author ID to establish ownership.
        if (request.getAuthorId() != null && request.getAuthorId() != author.getId()) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN,
                    "You can only create blogs as yourself");
        }

        Blog blog = new Blog();
        blog.setTitle(request.getTitle().trim());
        blog.setContent(request.getContent());
        blog.setCategory(request.getCategory().trim());
        blog.setAuthor(author);

        return convertToDTO(blogRepository.saveAndFlush(blog));
    }

    @Transactional(readOnly = true)
    public PageResponseDTO<BlogResponseDTO> getBlogs(int page, int size) {
        Pageable pageable = createPageRequest(page, size);
        return PageResponseDTO.from(blogRepository.findByExpiresAtAfter(
                LocalDateTime.now(), pageable).map(this::convertToDTO));
    }

    @Transactional(readOnly = true)
    public PageResponseDTO<BlogResponseDTO> searchBlogsByAuthor(String author, int page, int size) {
        if (author == null || author.isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Author name is required");
        }
        Pageable pageable = createPageRequest(page, size);
        return PageResponseDTO.from(blogRepository
                .findByAuthor_NameContainingIgnoreCaseAndExpiresAtAfter(
                        author.strip(), LocalDateTime.now(), pageable)
                .map(this::convertToDTO));
    }

    private Pageable createPageRequest(int page, int size) {
        if (page < 0 || size < 1 || size > 100 || (long) page * size > Integer.MAX_VALUE) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Page must be non-negative, size must be between 1 and 100, and offset must be within range");
        }
        // The ID breaks ties so that equal creation timestamps have a stable order.
        return PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "createdAt", "id"));
    }

    @Transactional(readOnly = true)
    public BlogResponseDTO getBlogById(Long id) {
        return convertToDTO(findActiveBlog(id));
    }

    @Transactional
    public BlogResponseDTO updateBlog(Long id, UpdateBlogRequestDTO request, String authenticatedEmail) {
        Blog blog = findActiveBlog(id);
        requireOwner(blog, authenticatedEmail);

        blog.setTitle(request.getTitle().trim());
        blog.setContent(request.getContent());
        blog.setCategory(request.getCategory().trim());
        blogRepository.flush();

        return convertToDTO(blog);
    }

    @Transactional
    public void deleteBlog(Long id, String authenticatedEmail) {
        Blog blog = findActiveBlog(id);
        requireOwner(blog, authenticatedEmail);
        blogRepository.delete(blog);
    }

    @Transactional
    public long DeleteExpiredBlogs() {
        return blogRepository.deleteByExpiresAtLessThanEqual(LocalDateTime.now());
    }

    private Blog findActiveBlog(Long id) {
        return blogRepository.findByIdAndExpiresAtAfter(id, LocalDateTime.now())
                .orElseThrow(() -> new ResourceNotFoundException("Blog not found or expired"));
    }

    private void requireOwner(Blog blog, String authenticatedEmail) {
        if (!blog.getAuthor().getEmail().equals(authenticatedEmail)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN,
                    "Only the blog author can modify this blog");
        }
    }

    private BlogResponseDTO convertToDTO(Blog blog) {
        return new BlogResponseDTO(
                blog.getId(), blog.getTitle(), blog.getContent(), blog.getCategory(),
                blog.getAuthor().getId(), blog.getAuthor().getName(), blog.getCreatedAt(),
                blog.getUpdatedAt(), blog.getExpiresAt());
    }
}
