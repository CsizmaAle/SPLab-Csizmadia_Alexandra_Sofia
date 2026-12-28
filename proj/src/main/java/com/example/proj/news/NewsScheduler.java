package com.example.proj.news;

import com.example.proj.commands.AsyncCommandExecutor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import java.util.List;
import java.util.concurrent.CompletableFuture;

// aduce stirile periodic si la cerere, prin executorul async
@Component
public class NewsScheduler {
    @Autowired private List<NewsSource> sources;
    @Autowired private NewsPipeline pipeline;
    @Autowired private AsyncCommandExecutor executor;

    public CompletableFuture<Integer> fetch() { return executor.execute(new FetchNewsCommand(sources, pipeline)); }

    @Scheduled(fixedDelayString = "${news.fetch-interval-ms}", initialDelayString = "${news.initial-delay-ms:10000}")
    void scheduledFetch() { fetch(); }
}
