package com.prodops.sentinel.rag;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.*;
import org.springframework.ai.document.Document;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.io.support.PathMatchingResourcePatternResolver;

@Configuration
public class RunbookIngestionService {
    /** File name convention: serviceName__title.md. Stable IDs make restarts upsert. */
    @Bean
    ApplicationRunner ingest(VectorStore store) {
        return args -> {
            var docs = new ArrayList<Document>();
            for (var r : new PathMatchingResourcePatternResolver().getResources("classpath:knowledge/*.md")) {
                String file = Objects.requireNonNull(r.getFilename());
                docs.add(new Document(UUID.nameUUIDFromBytes(file.getBytes(StandardCharsets.UTF_8)).toString(),
                        r.getContentAsString(StandardCharsets.UTF_8),
                        Map.of("source", file, "serviceName", file.split("__")[0])));
            }
            if (!docs.isEmpty()) store.add(docs);
        };
    }
}
