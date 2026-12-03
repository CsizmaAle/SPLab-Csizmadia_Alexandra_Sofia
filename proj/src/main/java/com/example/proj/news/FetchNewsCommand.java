package com.example.proj.news;

import com.example.proj.commands.Command;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import java.util.List;

// aduce stirile din toate sursele; intoarce cate stiri noi s-au salvat
public record FetchNewsCommand(List<NewsSource> sources, NewsPipeline pipeline) implements Command<Integer> {
    private static final Logger log = LoggerFactory.getLogger(FetchNewsCommand.class);

    @Override
    public Integer execute() {
        int added = 0;
        for (NewsSource s : sources) {
            try {
                added += (int) s.fetch().stream().filter(a -> pipeline.process(a).isPresent()).count();
            } catch (RuntimeException e) { // un feed picat nu le opreste pe celelalte
                log.warn("feed sarit: {}", s, e);
            }
        }
        return added;
    }
}
