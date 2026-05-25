package com.pineapple.pineappleaiagent.rag;

import jakarta.annotation.Resource;
import org.springframework.ai.document.Document;
import org.springframework.ai.embedding.EmbeddingModel;
import org.springframework.ai.vectorstore.SimpleVectorStore;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

/**
 * NBA应用向量数据库配置（初始化基于内存的向量数据库Bean）
 */
@Configuration
public class NBAAppVectorStoreConfig {
    @Resource
    private NBAAppDocumentLoader nbaAppDocumentLoader;

    @Resource
    private MyKeywordEnricher myKeywordEnricher;

    @Resource
    private  MyTokenTextSplitter myTokenTextSplitter;
    @Bean
    VectorStore nbaAppVectorStore(EmbeddingModel dashscopeEmbeddingModel){
        SimpleVectorStore simpleVectorStore = SimpleVectorStore.builder(dashscopeEmbeddingModel).build();
        //加载文档
        List<Document> documentList = nbaAppDocumentLoader.loadMarkdowns();
//        //自主切分
//        List<Document> splitDocuments = myTokenTextSplitter.splitCustomized(documentList);
        //自动补充关键词元信息
        List<Document> enrichedDocuments = myKeywordEnricher.enrichDocuments(documentList);
        simpleVectorStore.add(enrichedDocuments);
        return simpleVectorStore;
    }
} 
