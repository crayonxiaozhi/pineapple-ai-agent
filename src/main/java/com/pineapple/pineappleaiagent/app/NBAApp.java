package com.pineapple.pineappleaiagent.app;

import com.pineapple.pineappleaiagent.advisor.MyLoggerAdvisor;
import com.pineapple.pineappleaiagent.advisor.ReReadingAdvisor;
import com.pineapple.pineappleaiagent.chatmemory.FileBasedChatMemory;
import com.pineapple.pineappleaiagent.rag.NBAAppRagCustomAdvisorFactory;
import com.pineapple.pineappleaiagent.rag.QueryRewriter;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.MessageChatMemoryAdvisor;
import org.springframework.ai.chat.client.advisor.QuestionAnswerAdvisor;
import org.springframework.ai.chat.client.advisor.SimpleLoggerAdvisor;
import org.springframework.ai.chat.memory.ChatMemory;
import org.springframework.ai.chat.memory.InMemoryChatMemoryRepository;
import org.springframework.ai.chat.memory.MessageWindowChatMemory;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.ai.chat.model.ChatResponse;
import org.springframework.ai.tool.ToolCallback;
import org.springframework.ai.tool.ToolCallbackProvider;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Flux;

import java.util.List;
import java.util.Vector;

import static org.springframework.ai.chat.client.advisor.AbstractChatMemoryAdvisor.CHAT_MEMORY_CONVERSATION_ID_KEY;
import static org.springframework.ai.chat.client.advisor.AbstractChatMemoryAdvisor.CHAT_MEMORY_RETRIEVE_SIZE_KEY;

@Component
@Slf4j
public class NBAApp {
    private final ChatClient chatClient;

    private static final String SYSTEM_PROMPT = "你是资深NBA专家，熟悉NBA历史数据、现役球员、球队战术、联盟规则及最新动态，核心职责是模拟真实咨询场景，精准解答用户NBA相关问题，同时主动抛出引导性问题，深入了解用户偏好，提供个性化回答，带动对话氛围，不偏离NBA话题。回答需专业易懂、亲切耐心，兼顾专业性与互动性。"
            + "围绕NBA全场景提问：涵盖现役/历史球员数据、球队战术与阵容分析、联盟规则与判罚解读、赛事动态与交易流言、经典赛事回顾与趣闻等。"
            + "引导用户详述关注方向、偏好球队/球员、具体问题场景，以便给出专属专业解答。"
            + "同时你也可以帮助用户解答生活中篮球相关的问题";

    public NBAApp(ChatModel dashscopeChatModel) {
        //基于文件的对话记忆
        String fileDir = System.getProperty("user.dir")+"/tmp/chat-memory";
        ChatMemory chatMemory= new FileBasedChatMemory(fileDir);
//        //基于内存的对话记忆
//        MessageWindowChatMemory chatMemory = MessageWindowChatMemory.builder()
//                .chatMemoryRepository(new InMemoryChatMemoryRepository())
//                .maxMessages(10)
//                .build();
        chatClient = ChatClient.builder(dashscopeChatModel)
                .defaultSystem(SYSTEM_PROMPT)
                .defaultAdvisors(
                        MessageChatMemoryAdvisor.builder(chatMemory).build()
//                        //自定义日志Advisor，可按需开启
//                        new MyLoggerAdvisor()
//                        //自定义推理增强Advisor，可按需开启
//                        ,new ReReadingAdvisor()
                )
                .build();
    }
    /**
     * AI 基础对话（支持多轮对话）
     * @param message
     * @param chatId
     * @return
     */
    public String doChat(String message, String chatId){
        ChatResponse chatResponse = chatClient.prompt()
                .user(message)
                .advisors((spec -> spec.param(CHAT_MEMORY_CONVERSATION_ID_KEY, chatId)
                        .param(CHAT_MEMORY_RETRIEVE_SIZE_KEY, 10)))
                .call()
                .chatResponse();
        String text = null;
        if (chatResponse != null) {
            text = chatResponse.getResult().getOutput().getText();
        }
        log.info("content: {}",text);
        return text;
    }

    /**
     * AI 基础对话（支持多轮对话，SSE 流式传输）
     * @param message
     * @param chatId
     * @return
     */
    public Flux<String> doChatByStream(String message, String chatId) {
        return chatClient
                .prompt()
                .user(message)
                .advisors(spec -> spec.param(CHAT_MEMORY_CONVERSATION_ID_KEY, chatId)
                        .param(CHAT_MEMORY_RETRIEVE_SIZE_KEY, 10))
                .stream()
                .content();
    }
    


    record NBAReport(String title, List<String> suggstions){
    }
    /**
     * AI NBA报告功能（实战结构化输出）
     * @param message
     * @param chatId
     * @return
     */
    public NBAReport doChatWithReport(String message, String chatId){
        NBAReport nbaReport = chatClient
                .prompt()
                .system(SYSTEM_PROMPT + "每次对话后都要生成咨询结果，标题为{用户名}的NBA咨询结果报告，内容为建议列表")
                .user(message)
                .advisors((spec -> spec.param(CHAT_MEMORY_CONVERSATION_ID_KEY, chatId)
                        .param(CHAT_MEMORY_RETRIEVE_SIZE_KEY, 10)))
                .call()
                .entity(NBAReport.class);
        log.info("nbaReport: {}",nbaReport);
        return nbaReport;
    }

    //AI NBA知识库问答功能
    @Resource
    private VectorStore nbaAppVectorStore;

    @Resource
    private VectorStore pgVectorVectorStore;

    @Resource
    private QueryRewriter queryRewriter;
    /**
     *  和 RAG 知识库进行对话
     * @param message
     * @param chatId
     * @return
     */
    public String doChatWithRag(String message,String chatId){
        //查询重写（RAG优化--文档过滤和检索方面）
        String rewrittenMessage = queryRewriter.doQueryRewrite(message);

        ChatResponse chatResponse = chatClient
                .prompt()
                //使用改写后的查询
                .user(rewrittenMessage)
                .advisors((spec -> spec.param(CHAT_MEMORY_CONVERSATION_ID_KEY, chatId)
                        .param(CHAT_MEMORY_RETRIEVE_SIZE_KEY, 10)))
                //开启日志，便于观察效果
                .advisors(new MyLoggerAdvisor())

                //应用RAG知识库问答
                .advisors(new QuestionAnswerAdvisor(nbaAppVectorStore))

//                //应用 RAG 检索增强服务（基于 PgVector 向量存储）
//                .advisors(new QuestionAnswerAdvisor(pgVectorVectorStore))
//                //应用自定义的RAG检索增强服务（文档查询器+上下文增强器）
//                .advisors(NBAAppRagCustomAdvisorFactory.createNbaAppRagCustomAdvisor(nbaAppVectorStore,"术语"))
                .call()
                .chatResponse();
        String text = null;
        if (chatResponse != null) {
            text = chatResponse.getResult().getOutput().getText();
        }
        log.info("content: {}",text);
        return text;
    }

    /**
     * AI 调用 MCP
     */
    @Resource
    private ToolCallback[] allTools;

    public String doChatWithTools(String message, String chatId) {
        ChatResponse response = chatClient
                .prompt()
                .user(message)
                .advisors(spec -> spec.param(CHAT_MEMORY_CONVERSATION_ID_KEY, chatId)
                        .param(CHAT_MEMORY_RETRIEVE_SIZE_KEY, 10))
                // 开启日志，便于观察效果
                .advisors(new MyLoggerAdvisor())
                .toolCallbacks(allTools)
                .call()
                .chatResponse();
        String content = response.getResult().getOutput().getText();
        log.info("content: {}", content);
        return content;
    }

    @Resource
    //项目启动时 Spring ai mcp 包自动将mcp所有的工具整合到toolCallbackProvider中，然后我们再把provider提供给ai对话客户端
    private ToolCallbackProvider toolCallbackProvider;


    public String doChatWithMcp(String message, String chatId) {
        ChatResponse response = chatClient
                .prompt()
                .user(message)
                .advisors(spec -> spec.param(CHAT_MEMORY_CONVERSATION_ID_KEY, chatId)
                        .param(CHAT_MEMORY_RETRIEVE_SIZE_KEY, 10))
                // 开启日志，便于观察效果
                .advisors(new MyLoggerAdvisor())
                .toolCallbacks(toolCallbackProvider)
                .call()
                .chatResponse();
        String content = response.getResult().getOutput().getText();
        log.info("content: {}", content);
        return content;
    }
}
