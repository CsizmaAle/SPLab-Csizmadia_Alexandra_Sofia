package com.example.proj.controllers;

import com.example.proj.commands.RequestTracker;
import com.example.proj.news.NewsScheduler;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import java.util.Map;

@RestController
public class NewsController {
    @Autowired private NewsScheduler scheduler;
    @Autowired private RequestTracker tracker;

    // statusul se vede la GET /requests/{id}
    @PostMapping("/news/fetch") @ResponseStatus(HttpStatus.ACCEPTED)
    public Map<String, String> fetch() { return Map.of("requestId", tracker.track(scheduler.fetch())); }
}
