package dev.rehm.lingua.conversation;


import dev.rehm.lingua.core.dto.LlmConversation;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.locks.ReentrantLock;
import java.util.function.Supplier;

public class ConversationMessage {

    private final UUID uuid;
    private final List<LlmConversation> messages;
    private final ReentrantLock executionLock = new ReentrantLock();

    public ConversationMessage() {
        this.uuid = UUID.randomUUID();
        this.messages = new ArrayList<>();
    }

    public <T> T executeSerialized(Supplier<T> action) {

        executionLock.lock();

        try {
            return action.get();
        } finally {
            executionLock.unlock();
        }
    }


    public synchronized void addMessages(List<LlmConversation> message){
        this.messages.addAll(message);
    }

    public synchronized List<LlmConversation> getMessages() {
        return List.copyOf(messages);
    }

    public UUID getUuid() {
        return uuid;
    }

}