package com.example.digital_queue.repository;

import com.example.digital_queue.entity.QueuePlace;
import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

@Repository
public class InMemoryQueuePlaceRepository implements QueuePlaceRepository{

    private final HashMap<Long, QueuePlace> queuePlaceTable = new HashMap<>();
    private Long id = 0L;

    @Override
    public QueuePlace save(QueuePlace queuePlace) {
        if (queuePlace.getId() == null){
            queuePlace.setId(++id);
        }
        queuePlaceTable.put(queuePlace.getId(), queuePlace);
        return queuePlace;
    }

    @Override
    public QueuePlace findById(Long id) {
        return queuePlaceTable.get(id);
    }

    @Override
    public void deleteById(Long id) {
        queuePlaceTable.remove(id);
    }

    @Override
    public List<QueuePlace> findAllByQueueId(Long queueId) {
        List<QueuePlace> queuePlaces = new ArrayList<>();
        for(QueuePlace queuePlace: queuePlaceTable.values()){
            if(queuePlace.getQueueId().equals(queueId)){
                queuePlaces.add(queuePlace);
            }
        }
        return queuePlaces;
    }

    @Override
    public QueuePlace findByQueueIdAndUserId(Long queueId, Long userId) {
        for(QueuePlace queuePlace: queuePlaceTable.values()){
            if(queuePlace.getQueueId().equals(queueId) && queuePlace.getUserId().equals(userId)){
                return queuePlace;
            }
        }
        return null;
    }


}
