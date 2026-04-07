package service;

import domain.event.Event;
import domain.event.RaceEvent;
import domain.user.Duck;
import domain.user.User;
import domain.user.ObserverUser;
import observer.Observer;
import repository.EventDbRepository;
import exceptions.EventException;
import factory.EventFactory;
import repository.Page;
import repository.Pageable;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.CyclicBarrier;
import java.util.concurrent.*;

public class EventService {
    private EventDbRepository eventRepository;
    private UserProvider userProvider;
    private final ExecutorService executor = Executors.newFixedThreadPool(4);

    public EventService(EventDbRepository eventRepository, UserProvider userProvider) {
        this.eventRepository = eventRepository;
        this.userProvider = userProvider;
    }

    public void removeEvent(Long id){
        Event event = eventRepository.getEntityById(id);
        if (event == null) {
            throw new EventException("Event does not exist!");
        }
        eventRepository.removeEntityById(id);
    }

    public void registerUserToEvent(User user, RaceEvent event) {
        CompletableFuture.runAsync(() -> {
            try {
                eventRepository.register(user.getId(), event.getId());
                System.out.println("Notificare trimisa asincron pentru: " + user.getUsername());
            } catch (Exception e) {
                e.printStackTrace();
            }
        }, executor);
    }

    public void runRace(List<User> participants) {
        int n = participants.size();

        CyclicBarrier startLine = new CyclicBarrier(n, () -> {
            System.out.println(">>> TOTI SUNT LA START! CURSA INCEPE! <<<");
        });

        CountDownLatch finishLine = new CountDownLatch(n);

        for (User u : participants) {
            new Thread(() -> {
                try {
                    System.out.println(u.getUsername() + " se pregateste...");

                    startLine.await();

                    long duration = 20000;

                    if (u instanceof Duck) {
                        Duck duck = (Duck) u;

                        long speedBonus = (long) (duck.getSpeed() * 500);

                        long staminaBonus = (long) (duck.getResistance() * 200);

                        long luckFactor = (long) ((Math.random() * 4000) - 2000);

                        duration = duration - speedBonus - staminaBonus + luckFactor;
                    }
                    if (duration < 5000) duration = 5000;
                    if (duration > 30000) duration = 30000;
                    Thread.sleep(duration);

                    System.out.println(u.getUsername() + " a trecut linia de sosire! (Timp: " + (duration/1000.0) + "s)");
                } catch (Exception e) {
                    e.printStackTrace();
                } finally {
                    finishLine.countDown();
                }
            }).start();
        }

        CompletableFuture.runAsync(() -> {
            try {
                finishLine.await();
                System.out.println(">>> Evenimentul s-a incheiat! Felicitari tuturor! <<<");
            } catch (InterruptedException e) {
                e.printStackTrace();
            }
        });
    }

    public void shutdown() {
        executor.shutdown();
    }

    public Event createGeneralEvent(String name, String description) {
        Long id = eventRepository.getNextId();
        Event event = EventFactory.createEvent(id, name, description);
        eventRepository.addEntity(event);
        return event;
    }

    public RaceEvent createRaceEvent(String name, String description, int numberOfLanes) {
        Long id = eventRepository.getNextId();
        RaceEvent event = EventFactory.createRaceEvent(id, name, description, numberOfLanes);
        eventRepository.addEntity(event);
        return event;
    }

    public List<Event> getAllEvents() {
        return eventRepository.getAllEntities();
    }

    public Page<Event> getAllEvents(Pageable pageable) {
        return eventRepository.findAll(pageable);
    }

    public Event getEventById(Long id) {
        return eventRepository.getEntityById(id);
    }

    public void subscribeUserToEvent(Long eventId, Long userId) {
        Event event = eventRepository.getEntityById(eventId);
        User user = userProvider.getUserById(userId);

        if (event == null || user == null) {
            throw new EventException("Event or User does not exist!");
        }

        eventRepository.addSubscriber(eventId, userId);

        ObserverUser newObserver = new ObserverUser(user);
        event.subscribe(newObserver);

        System.out.println("User " + user.getUsername() + " subscribed to event: " + event.getName());
    }

    public void unsubscribeUserFromEvent(Long eventId, Long userId) {
        Event event = eventRepository.getEntityById(eventId);
        User user = userProvider.getUserById(userId);

        if (event == null || user == null) {
            throw new EventException("Event or user does not exist!");
        }

        eventRepository.removeSubscriber(eventId, userId);

        Observer toRemove = null;
        for (Observer obs : event.getSubscribers()) {
            if (obs instanceof ObserverUser) {
                User u = ((ObserverUser) obs).getUser();
                if (u.getId().equals(userId)) {
                    toRemove = obs;
                    break;
                }
            }
        }
        if (toRemove != null) {
            event.unsubscribe(toRemove);
        }
    }

    public void addParticipantToRace(RaceEvent race, Long duckId) {
        User user = userProvider.getUserById(duckId);
        if (!(user instanceof Duck)) {
            throw new EventException("This event does not accept persons!");
        }

        eventRepository.addParticipant(race.getId(), duckId);

        race.addParticipant((Duck) user);
    }

    public void notifyEventSubscribers(Long eventId, String message) {
        Event event = eventRepository.getEntityById(eventId);
        if (event == null) {
            throw new EventException("Event does not exist!");
        }
        event.notifyObservers(message);
    }

    public void validateRace(RaceEvent race) {
        race.validateRace();
    }

    public List<Duck> getAvailableDucks() {
        List<Duck> allSwimming = new ArrayList<>();
        allSwimming.addAll(userProvider.getAllSwimmingDucks());
        allSwimming.addAll(userProvider.getAllFlyingAndSwimmingDucks());
        return allSwimming;
    }
}