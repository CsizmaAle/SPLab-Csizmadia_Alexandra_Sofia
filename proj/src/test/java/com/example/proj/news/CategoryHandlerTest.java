package com.example.proj.news;

import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@Tag("unit")
class CategoryHandlerTest {
    NewsContext context(String title, String summary) { return new NewsContext(new Article(title, summary, "https://x/1", Instant.now(), "")); }

    @ParameterizedTest @CsvSource({
        "New RANSOMWARE strain, '', ransomware",
        "CVE-2026-1234 patched, '', vulnerability",
        "Weather today, '', other",
        "Phishing kit sold, '', phishing",
        "Chrome Vulnerability fixed, '', vulnerability",
        "Zero-Day in routers, '', vulnerability",
        "Retailer data breach, '', breach",
        "Passwords leaked, '', breach",
        "New malware family, '', malware",
        "Banking trojan returns, '', malware",
        "Backdoor in plugin, '', malware",
        "Quiet title, 'a phishing campaign', phishing",
        "Ransomware gang exploits CVE-2026-1, '', ransomware",
        "Data leak via backdoor, '', breach"})
    void tagsByKeywords(String title, String summary, String tag) {
        NewsContext c = context(title, summary);
        new CategoryHandler().handle(c);
        assertThat(c.tag).isEqualTo(tag);
    }

    @Test void handlerPassesToNext() {
        List<NewsContext> seen = new ArrayList<>();
        NewsHandler first = new CategoryHandler(), spy = new NewsHandler() { @Override public void handle(NewsContext c) { seen.add(c); } };
        assertThat(first.setNext(spy)).isSameAs(spy);
        NewsContext c = context("t", "");
        first.handle(c);
        assertThat(seen).containsExactly(c);
    }
}
