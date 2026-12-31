package com.ranjeet.blogging_proj.Service;

import com.ranjeet.blogging_proj.dto.BlogRequestDTO;
import com.ranjeet.blogging_proj.dto.BlogResponseDTO;
import com.ranjeet.blogging_proj.dto.UpdateBlogRequestDTO;
import com.ranjeet.blogging_proj.entity.Blog;
import com.ranjeet.blogging_proj.entity.User;
import com.ranjeet.blogging_proj.exception.ResourceNotFoundException;
import com.ranjeet.blogging_proj.repository.BlogRepository;
import com.ranjeet.blogging_proj.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;


import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class BlogService {

    private final BlogRepository blogRepository;
    private final UserRepository userRepository;

    @Transactional
    public BlogResponseDTO createBlog(BlogRequestDTO request) {
        User author = userRepository
                .findById(request.getAuthorId())
                .orElseThrow(() ->
                       new ResourceNotFoundException(
                               "Author not fround"
                       ));

        Blog blog = new Blog();

        blog.setTitle(request.getTitle().trim());
        blog.setContent((request.getContent()));
        blog.setCategory(request.getCategory().trim());

        blog.setAuthor(author);

        Blog savedBlog = blogRepository.save(blog);

        return new BlogResponseDTO(
                savedBlog.getId(),
                savedBlog.getTitle(),
                savedBlog.getContent(),
                savedBlog.getCategory(),
                savedBlog.getAuthor().getId(),
                savedBlog.getAuthor().getName(),
                savedBlog.getCreatedAt(),
                savedBlog.getUpdatedAt(),
                savedBlog.getExpiresAt()
        );
    }

    @Transactional(readOnly = true)
    public BlogResponseDTO getBlogById(Long id) {

        Blog blog = blogRepository
                .findByIdAndExpiresAtAfter(id, LocalDateTime.now())
                .orElseThrow(() ->
                       new ResourceNotFoundException(
                               "Blog not found or Expired"
                               )
                );

        return convertToDTO(blog);
    }
    private BlogResponseDTO convertToDTO(Blog blog) {
        return new BlogResponseDTO(
                blog.getId(),
                blog.getTitle(),
                blog.getContent(),
                blog.getCategory(),
                blog.getAuthor().getId(),
                blog.getAuthor().getName(),
                blog.getCreatedAt(),
                blog.getUpdatedAt(),
                blog.getExpiresAt()
        );
    }

    @Transactional(readOnly = true)
    public List<BlogResponseDTO> searchBlogsByAuthor(String author) {

        if (author == null || author.isBlank()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Author name is required"
            );
        }

        List<Blog> blogs = blogRepository
                .findByAuthor_NameContainingIgnoreCaseAndExpiresAtAfterOrderByCreatedAtDesc(
                        author.strip(),
                        LocalDateTime.now()
                );

        return blogs.stream()
                .map(this::convertToDTO)
                .toList();
    }

    @Transactional
    public long DeleteExpiredBlogs(){
        LocalDateTime currentTime = LocalDateTime.now();
        long deletedCount = blogRepository
                .deleteByExpiresAtLessThanEqual(currentTime);
        return deletedCount;
    }

    @Transactional
    public BlogResponseDTO updateBlog(
            Long id, UpdateBlogRequestDTO request
    ){
        Blog blog = blogRepository
                .findByIdAndExpiresAtAfter(
                        id,LocalDateTime.now()
                )
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                            "Blog Not found or Expiredddd"
                                )
                        );
        blog.setTitle(request.getTitle());
        blog.setContent(request.getContent());
        blog.setCategory(request.getCategory().trim());

        blogRepository.flush();

        return convertToDTO(blog);

    }

    public void deleteBlog(Long id){
        Blog blog = blogRepository
                .findByIdAndExpiresAtAfter(
                        id,LocalDateTime.now()

                )
                .orElseThrow(()->
                        new ResourceNotFoundException("Blog Not FounD or Expired"));
        blogRepository.delete(blog);

    }
    }

