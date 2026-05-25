package com.pineapple.pineappleaiagent.rag;

import org.springframework.ai.document.Document;
import org.springframework.ai.embedding.BatchingStrategy;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import java.util.ArrayList;
import java.util.List;

@Configuration
public class EmbeddingBatchConfig {

    /**
     * 自定义嵌入模型批量策略，限制每批次最多10条（适配通义千问API限制）
     */
    @Bean
    public BatchingStrategy dashScopeBatchingStrategy() {
        return documents -> {
            List<List<Document>> batches = new ArrayList<>();
            int batchSize = 10; // 每批次最多10条
            for (int i = 0; i < documents.size(); i += batchSize) {
                int endIndex = Math.min(i + batchSize, documents.size());
                batches.add(documents.subList(i, endIndex));
            }
            return batches;
        };
    }
}