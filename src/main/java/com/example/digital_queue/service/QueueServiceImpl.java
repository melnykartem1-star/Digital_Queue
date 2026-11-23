package com.example.digital_queue.service;

import com.example.digital_queue.dto.QueueRequest;
import com.example.digital_queue.dto.QueueResponse;
import com.example.digital_queue.entity.Queue;
import com.example.digital_queue.entity.User;
import com.example.digital_queue.exception.AccessDeniedException;
import com.example.digital_queue.exception.NoSuchResourceException;
import com.example.digital_queue.mapper.QueueMapper;
import com.example.digital_queue.repository.QueuePlaceRepository;
import com.example.digital_queue.repository.QueueRepository;
import com.example.digital_queue.repository.UserRepository;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class QueueServiceImpl implements QueueService{

    private final QueueRepository queueRepository;
    private final UserRepository userRepository;
    private final QueuePlaceRepository queuePlaceRepository;
    private final QueueMapper queueMapper;

    public QueueServiceImpl(QueueRepository queueRepository, UserRepository userRepository, QueuePlaceRepository queuePlaceRepository, QueueMapper queueMapper) {
        this.queueRepository = queueRepository;
        this.userRepository = userRepository;
        this.queuePlaceRepository = queuePlaceRepository;
        this.queueMapper = queueMapper;
    }

    @Override
    public QueueResponse createQueue(Long userId, QueueRequest queueRequest) {
        if (userId == null || queueRequest == null || queueRequest.title() == null || queueRequest.title().isBlank()) {
            throw new IllegalArgumentException("ID користувача та заголовок черги не можуть бути порожніми");
        }
        User owner = userRepository.findById(userId);
        if (owner == null) {
            throw new NoSuchResourceException("Користувача не знайдено");
        }
        Queue queue = queueMapper.toEntity(queueRequest);
        queue.setOwnerId(userId);
        Queue savedQueue = queueRepository.save(queue);
        return queueMapper.toResponse(savedQueue, owner.getName(), 0);
    }

    @Override
    public QueueResponse updateQueue(Long userId, Long queueId, QueueRequest queueRequest) {
        if (queueRequest == null || queueRequest.title() == null || queueRequest.title().isBlank()) {
            throw new IllegalArgumentException("Заголовок черги не можуть бути порожніми");
        }
        Queue oldQueue = getOwnedQueue(userId, queueId);
        oldQueue.setTitle(queueRequest.title());
        Queue savedQueue = queueRepository.save(oldQueue);
        return mapToQueueResponse(savedQueue);

    }

    @Override
    public QueueResponse getQueueById(Long queueId) {
        if (queueId == null) {
            throw new IllegalArgumentException("ID черги не може бути порожнім");
        }
        Queue queue = queueRepository.findById(queueId);
        if (queue == null) {
            throw new NoSuchResourceException("Чергу не знайдено");
        }
        return mapToQueueResponse(queue);
    }

    @Override
    public List<QueueResponse> getAllActiveQueues() {
        List<QueueResponse> queueResponseList = new ArrayList<>();
        for (Queue queue : queueRepository.findAllActive()) {
            queueResponseList.add(mapToQueueResponse(queue));
        }
        return queueResponseList;
    }

    @Override
    public void closeQueue(Long userId, Long queueId) {
        Queue queue = getOwnedQueue(userId, queueId);
        queue.setClosed(true);
        queueRepository.save(queue);
    }

    @Override
    public void deleteQueueById(Long userId, Long queueId) {
        getOwnedQueue(userId, queueId);
        queueRepository.deleteById(queueId);
    }

    private Queue getOwnedQueue(Long userId, Long queueId) {
        if (userId == null || queueId == null) {
            throw new IllegalArgumentException("ID користувача та черги не можуть бути порожніми");
        }
        User user = userRepository.findById(userId);
        if (user == null) {
            throw new NoSuchResourceException("Користувача не знайдено");
        }
        Queue queue = queueRepository.findById(queueId);
        if (queue == null) {
            throw new NoSuchResourceException("Чергу не знайдено");
        }
        if (!queue.getOwnerId().equals(userId)) {
            throw new AccessDeniedException("Користувач не має прав на управління чергою");
        }
        return queue;
    }

    private QueueResponse mapToQueueResponse(Queue queue) {
        User owner = userRepository.findById(queue.getOwnerId());
        String ownerName = (owner != null) ? owner.getName() : "Видалений користувач";
        int totalParticipants = queuePlaceRepository.findAllByQueueId(queue.getId()).size();
        return queueMapper.toResponse(queue, ownerName, totalParticipants);
    }
}
