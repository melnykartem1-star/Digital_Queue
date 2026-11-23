package com.example.digital_queue.repository;

import com.example.digital_queue.entity.Queue;
import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

@Repository
public class InMemoryQueueRepository implements QueueRepository{

    private final HashMap<Long, Queue> queueTable = new HashMap<>();
    private Long id = 0L;

    @Override
    public Queue save(Queue queue) {
        if (queue.getId() == null){
            queue.setId(++id);
        }
        queueTable.put(queue.getId(), queue);
        return queue;
    }

    @Override
    public Queue findById(Long id) {
        Queue queue;
        if((queue = queueTable.get(id)) != null && queue.isActive()){
            return queue;
        }
        return null;
    }

    @Override
    public void deleteById(Long id) {
        Queue queue;
        if((queue = findById(id)) != null){
            queue.setActive(false);
        }
    }

    @Override
    public List<Queue> findAllActive() {
        List<Queue> queues = new ArrayList<>();
        for (Queue queue : queueTable.values()) {
            if (queue.isActive()) {
                queues.add(queue);
            }
        }
        return queues;
    }
}
