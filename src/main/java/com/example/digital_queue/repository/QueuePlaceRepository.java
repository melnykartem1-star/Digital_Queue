package com.example.digital_queue.repository;

import com.example.digital_queue.entity.QueuePlace;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface QueuePlaceRepository extends CrudRepository<QueuePlace, Long> {
    @Query(name = "QueuePlace.findAllByQueueIdOrdered")
    List<QueuePlace> findAllByQueueIdOrdered(@Param("queueId") Long queueId);
    Optional<QueuePlace> findByQueueIdAndUserId(Long queueId, Long userId);
    int countByQueueId(Long queueId);
    void deleteAllByQueueId(Long queueId);
    void deleteAllByUserId(Long userId);
}