package dev.rehm.lingua.conversation;


import dev.rehm.lingua.core.dto.item.LlmMessage;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.locks.ReentrantLock;
import java.util.function.Supplier;

public class Conversation {

    private final UUID uuid;
    private final List<LlmMessage> messages;
    private final ReentrantLock executionLock = new ReentrantLock();

    public Conversation() {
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

    public void executeSerialized(Runnable action){

        executionLock.lock();

        try {
             action.run();
        }finally {
            executionLock.unlock();
        }
    }


    public void addMessages(List<LlmMessage> message){
        executeSerialized(() -> { messages.addAll(message);
        });

    }

    public List<LlmMessage> getMessages() {
       return executeSerialized( () -> List.copyOf(messages));
    }

    public UUID getUuid() {
        return uuid;
    }

}