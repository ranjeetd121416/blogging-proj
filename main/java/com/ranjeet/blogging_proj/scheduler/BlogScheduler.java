package com.ranjeet.blogging_proj.scheduler;

import com.ranjeet.blogging_proj.Service.BlogService;
import lombok.RequiredArgsConstructor;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@RequiredArgsConstructor
@Component
public class BlogScheduler {
    private final BlogService blogService;

    @Scheduled(fixedDelay = 60000)
    public void removeExpiredBlogs(){
        long deletedCount = blogService.DeleteExpiredBlogs() ;

        System.out.println("Expired Blogs Deleted:" + deletedCount);
    }
}
