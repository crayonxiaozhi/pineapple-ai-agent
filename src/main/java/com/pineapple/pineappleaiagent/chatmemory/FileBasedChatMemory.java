package com.pineapple.pineappleaiagent.chatmemory;

import com.esotericsoftware.kryo.Kryo;
import com.esotericsoftware.kryo.io.Input;
import com.esotericsoftware.kryo.io.Output;
import lombok.extern.slf4j.Slf4j;
import org.objenesis.strategy.StdInstantiatorStrategy;
import org.springframework.ai.chat.memory.ChatMemory;
import org.springframework.ai.chat.messages.Message;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.locks.ReentrantLock;

@Slf4j
public class FileBasedChatMemory implements ChatMemory {

    private final String baseDir;
    private static final ThreadLocal<Kryo> KRYO_THREAD_LOCAL = ThreadLocal.withInitial(() -> {
        Kryo kryo = new Kryo();
        kryo.setRegistrationRequired(false);
        kryo.setInstantiatorStrategy(new StdInstantiatorStrategy());
        kryo.register(org.springframework.ai.chat.messages.UserMessage.class);
        kryo.register(org.springframework.ai.chat.messages.AssistantMessage.class);
        kryo.register(org.springframework.ai.chat.messages.SystemMessage.class);
        kryo.register(org.springframework.ai.chat.messages.ToolResponseMessage.class);
        kryo.register(java.util.ArrayList.class);
        return kryo;
    });

    private final Map<String, ReentrantLock> conversationLocks = new ConcurrentHashMap<>();

    public FileBasedChatMemory(String baseDir) {
        this.baseDir = baseDir;
        File dir = new File(baseDir);
        if (!dir.exists()) {
            dir.mkdirs();
        }
    }

    @Override
    public List<Message> get(String conversationId) {
        ReentrantLock lock = getLock(conversationId);
        lock.lock();
        try {
            return getOrCreate(conversationId);
        } finally {
            lock.unlock();
        }
    }

    public List<Message> get(String conversationId, int lastN) {
        ReentrantLock lock = getLock(conversationId);
        lock.lock();
        try {
            List<Message> all = getOrCreate(conversationId);
            if (lastN <= 0) return all;
            return all.stream().skip(Math.max(0, all.size() - lastN)).toList();
        } finally {
            lock.unlock();
        }
    }

    @Override
    public void add(String conversationId, List<Message> messages) {
        ReentrantLock lock = getLock(conversationId);
        lock.lock();
        try {
            List<Message> list = getOrCreate(conversationId);
            list.addAll(messages);
            save(conversationId, list);
        } finally {
            lock.unlock();
        }
    }

    @Override
    public void clear(String conversationId) {
        ReentrantLock lock = getLock(conversationId);
        lock.lock();
        try {
            File file = getFile(conversationId);
            if (file.exists()) file.delete();
        } finally {
            lock.unlock();
            conversationLocks.remove(conversationId);
        }
    }

    // ==================== 核心修复：Windows 文件不占用写入 ====================
    private void save(String conversationId, List<Message> messages) {
        File file = getFile(conversationId);
        Kryo kryo = KRYO_THREAD_LOCAL.get();

        // 直接写入目标文件，先关闭流再完成，彻底解决 Windows 文件占用
        try (Output output = new Output(new FileOutputStream(file))) {
            kryo.writeClassAndObject(output, messages);
        } catch (Exception e) {
            log.error("保存对话失败", e);
            throw new RuntimeException("Failed to save chat memory", e);
        }
    }

    private List<Message> getOrCreate(String conversationId) {
        File file = getFile(conversationId);
        if (!file.exists()) return new ArrayList<>();

        Kryo kryo = KRYO_THREAD_LOCAL.get();
        try (Input input = new Input(new FileInputStream(file))) {
            Object obj = kryo.readClassAndObject(input);
            return (List<Message>) obj;
        } catch (Exception e) {
            log.error("读取对话失败，返回空", e);
            return new ArrayList<>();
        }
    }

    private File getFile(String conversationId) {
        return new File(baseDir, conversationId + ".kryo");
    }

    private ReentrantLock getLock(String conversationId) {
        return conversationLocks.computeIfAbsent(conversationId, k -> new ReentrantLock());
    }
}