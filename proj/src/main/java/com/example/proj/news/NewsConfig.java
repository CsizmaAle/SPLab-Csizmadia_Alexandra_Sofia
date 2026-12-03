package com.example.proj.news;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import java.util.List;

@Configuration
public class NewsConfig {
    // cate un RssNewsSource pentru fiecare url din news.feeds; gol = nicio sursa
    @Bean
    List<NewsSource> newsSources(@Value("${news.feeds:}") List<String> urls) {
        return urls.stream().filter(u -> !u.isBlank()).<NewsSource>map(RssNewsSource::new).toList();
    }
}
