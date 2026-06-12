package com.example.aichatassistant.config;

import dev.langchain4j.data.embedding.Embedding;
import dev.langchain4j.data.segment.TextSegment;
import dev.langchain4j.model.embedding.EmbeddingModel;
import dev.langchain4j.model.output.Response;
import dev.langchain4j.store.embedding.EmbeddingMatch;
import dev.langchain4j.store.embedding.EmbeddingStore;
import lombok.Data;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

@Slf4j
@Data
@Configuration
@ConfigurationProperties(prefix = "vector-store")
public class VectorStoreConfig {

    private String path;

    @Bean
    public EmbeddingModel embeddingModel() {
        log.info("Initializing EmbeddingModel...");
        return new SimpleEmbeddingModel();
    }

    @Bean
    public EmbeddingStore<String> embeddingStore() {
        log.info("Initializing EmbeddingStore at path: {}", path);
        return new SimpleInMemoryEmbeddingStore();
    }

    public static class SimpleEmbeddingModel implements EmbeddingModel {
        @Override
        public Response<Embedding> embed(String text) {
            int length = text.length();
            float[] embedding = new float[384];
            for (int i = 0; i < 384; i++) {
                embedding[i] = (float) (Math.sin(i * length) * 0.5 + 0.5);
            }
            return Response.from(Embedding.from(embedding));
        }

        @Override
        public Response<List<Embedding>> embedAll(List<TextSegment> segments) {
            List<Embedding> embeddings = new ArrayList<>();
            for (TextSegment s : segments) {
                int length = s.text().length();
                float[] embedding = new float[384];
                for (int i = 0; i < 384; i++) {
                    embedding[i] = (float) (Math.sin(i * length) * 0.5 + 0.5);
                }
                embeddings.add(Embedding.from(embedding));
            }
            return Response.from(embeddings);
        }
    }

    public static class SimpleInMemoryEmbeddingStore implements EmbeddingStore<String> {
        
        private final Map<String, EmbeddingData> store = new ConcurrentHashMap<>();

        @Override
        public String add(Embedding embedding) {
            String id = UUID.randomUUID().toString();
            store.put(id, new EmbeddingData(id, embedding, ""));
            return id;
        }

        @Override
        public void add(String id, Embedding embedding) {
            store.put(id, new EmbeddingData(id, embedding, ""));
        }

        @Override
        public String add(Embedding embedding, String text) {
            String id = UUID.randomUUID().toString();
            store.put(id, new EmbeddingData(id, embedding, text));
            return id;
        }

        @Override
        public List<String> addAll(List<Embedding> embeddings, List<String> texts) {
            List<String> ids = new ArrayList<>();
            for (int i = 0; i < embeddings.size(); i++) {
                ids.add(add(embeddings.get(i), texts.get(i)));
            }
            return ids;
        }

        @Override
        public List<String> addAll(List<Embedding> embeddings) {
            List<String> ids = new ArrayList<>();
            for (Embedding embedding : embeddings) {
                String id = UUID.randomUUID().toString();
                add(id, embedding);
                ids.add(id);
            }
            return ids;
        }

        @Override
        public List<EmbeddingMatch<String>> findRelevant(Embedding embedding, int maxResults, double minScore) {
            List<ScoredText> scored = new ArrayList<>();
            for (EmbeddingData data : store.values()) {
                double score = cosineSimilarity(embedding, data.embedding);
                if (score >= minScore) {
                    scored.add(new ScoredText(data.text, score, data.id, data.embedding));
                }
            }
            scored.sort((a, b) -> Double.compare(b.score, a.score));
            List<EmbeddingMatch<String>> results = new ArrayList<>();
            for (int i = 0; i < Math.min(maxResults, scored.size()); i++) {
                ScoredText st = scored.get(i);
                results.add(new EmbeddingMatch<>(st.score, st.id, st.embedding, st.text));
            }
            return results;
        }

        private double cosineSimilarity(Embedding a, Embedding b) {
            float[] va = a.vector();
            float[] vb = b.vector();
            double dot = 0, normA = 0, normB = 0;
            int len = Math.min(va.length, vb.length);
            for (int i = 0; i < len; i++) {
                dot += va[i] * vb[i];
                normA += va[i] * va[i];
                normB += vb[i] * vb[i];
            }
            return dot / (Math.sqrt(normA) * Math.sqrt(normB));
        }

        private record EmbeddingData(String id, Embedding embedding, String text) {}
        private record ScoredText(String text, double score, String id, Embedding embedding) {}
    }
}