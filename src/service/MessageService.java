package service;

import domain.message.Message;
import domain.user.User;
import observer.MessageObserver;
import repository.MessageDbRepository;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.*;

public class MessageService {
    private MessageDbRepository repo;
    private List<MessageObserver> observers = new ArrayList<>();
    private final ExecutorService executor = Executors.newFixedThreadPool(4);

    public MessageService(MessageDbRepository repo) {
        this.repo = repo;
    }

    public void sendMessage(User from, User to, String text) {
        Long id = repo.getNextId();
        List<User> recipients = Collections.singletonList(to);
        Message msg = new Message(id, from, recipients, text, LocalDateTime.now());
        repo.addEntity(msg);
        notifyObservers();
    }

    public void sendMessageAsync(User from, User to, String text) {
        CompletableFuture.runAsync(() -> {
            try {
                Thread.sleep(500);
                sendMessage(from, to, text);
                System.out.println("Mesaj trimis in thread-ul: " + Thread.currentThread().getName());
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }, executor);
    }

    public void stopService() {
        executor.shutdown();
    }

    public void addObserver(MessageObserver observer) {
        observers.add(observer);
    }

    public void removeObserver(MessageObserver observer) {
        observers.remove(observer);
    }

    private void notifyObservers() {
        for (MessageObserver observer : observers) {
            observer.conversationChanged();
        }
    }

    public void sendReply(User from, User to, String text, Message originalMessage) {
        Long id = repo.getNextId();
        List<User> recipients = Collections.singletonList(to);
        Message msg = new Message(id, from, recipients, text, LocalDateTime.now());
        msg.setReply(originalMessage);
        repo.addEntity(msg);
        notifyObservers();
    }

    public List<Message> getConversation(Long id1, Long id2) {
        return repo.getConversation(id1, id2);
    }
}