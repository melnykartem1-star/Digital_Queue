package com.example.digital_queue.service;

import com.example.digital_queue.dto.queue_place.QueuePlaceRequest;
import com.example.digital_queue.dto.queue_place.QueuePlaceResponse;
import com.example.digital_queue.entity.Queue;
import com.example.digital_queue.entity.QueuePlace;
import com.example.digital_queue.entity.User;
import com.example.digital_queue.exception.AccessDeniedException;
import com.example.digital_queue.exception.AlreadyInQueueException;
import com.example.digital_queue.exception.NoSuchResourceException;
import com.example.digital_queue.exception.QueueClosedException;
import com.example.digital_queue.mapper.QueuePlaceMapper;
import com.example.digital_queue.repository.QueuePlaceRepository;
import com.example.digital_queue.repository.QueueRepository;
import com.example.digital_queue.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

@Service
@Transactional(readOnly = true)
public class QueuePlaceServiceImpl implements QueuePlaceService {

    private final QueuePlaceRepository queuePlaceRepository;
    private final QueueRepository queueRepository;
    private final UserRepository userRepository;
    private final QueuePlaceMapper queuePlaceMapper;

    public QueuePlaceServiceImpl(QueuePlaceRepository queuePlaceRepository,
                                 QueueRepository queueRepository,
                                 UserRepository userRepository,
                                 QueuePlaceMapper queuePlaceMapper) {
        this.queuePlaceRepository = queuePlaceRepository;
        this.queueRepository = queueRepository;
        this.userRepository = userRepository;
        this.queuePlaceMapper = queuePlaceMapper;
    }

    @Override
    @Transactional
    public QueuePlaceResponse joinQueue(QueuePlaceRequest request) {
        if (request == null || request.userId() == null || request.queueId() == null) {
            throw new IllegalArgumentException("ID користувача та черги не можуть бути порожніми");
        }

        User user = userRepository.findByIdAndIsActiveTrue(request.userId())
                .orElseThrow(() -> new NoSuchResourceException("Користувача не знайдено"));

        Queue queue = queueRepository.findByIdAndIsActiveTrue(request.queueId())
                .orElseThrow(() -> new NoSuchResourceException("Чергу не знайдено"));

        if (queue.isClosed()) {
            throw new QueueClosedException("Запис у цю чергу вже закрито");
        }

        if (queuePlaceRepository.findByQueueIdAndUserId(request.queueId(), request.userId()).isPresent()) {
            throw new AlreadyInQueueException("Користувач уже стоїть у цій черзі");
        }

        List<QueuePlace> currentPlaces = queuePlaceRepository.findAllByQueueIdOrdered(request.queueId());
        int peopleAhead = currentPlaces.size();
        int nextPosition = currentPlaces.stream()
                .mapToInt(QueuePlace::getPosition)
                .max()
                .orElse(0) + 1;

        QueuePlace newPlace = queuePlaceMapper.toEntity(nextPosition, user, queue);
        QueuePlace saved = queuePlaceRepository.save(newPlace);
        return queuePlaceMapper.toResponse(saved, peopleAhead);
    }

    @Override
    @Transactional
    public List<QueuePlaceResponse> joinQueueBatch(Long queueId, List<Long> userIds) {
        if (queueId == null || userIds == null || userIds.isEmpty()) {
            throw new IllegalArgumentException("ID черги та список користувачів не можуть бути порожніми");
        }

        Queue queue = queueRepository.findByIdAndIsActiveTrue(queueId)
                .orElseThrow(() -> new NoSuchResourceException("Чергу не знайдено"));

        if (queue.isClosed()) {
            throw new QueueClosedException("Запис у цю чергу вже закрито");
        }

        List<QueuePlace> currentPlaces = queuePlaceRepository.findAllByQueueIdOrdered(queueId);
        int peopleAhead = currentPlaces.size();
        int nextPosition = currentPlaces.stream()
                .mapToInt(QueuePlace::getPosition)
                .max()
                .orElse(0) + 1;

        List<QueuePlaceResponse> responses = new ArrayList<>();

        for (Long userId : userIds) {
            if (userId == null) {
                throw new IllegalArgumentException("ID користувача у списку не може бути null");
            }
            User user = userRepository.findByIdAndIsActiveTrue(userId)
                    .orElseThrow(() -> new NoSuchResourceException("Користувача з ID=" + userId + " не знайдено. Транзакцію скасовано"));

            if (queuePlaceRepository.findByQueueIdAndUserId(queueId, userId).isPresent()) {
                throw new AlreadyInQueueException("Користувач з ID=" + userId + " вже стоїть у цій черзі. Транзакцію скасовано");
            }

            QueuePlace place = queuePlaceMapper.toEntity(nextPosition++, user, queue);
            QueuePlace saved = queuePlaceRepository.save(place);
            responses.add(queuePlaceMapper.toResponse(saved, peopleAhead++));
        }

        return responses;
    }

    @Override
    public List<QueuePlaceResponse> getAllByQueueId(Long queueId) {
        if (queueId == null) {
            throw new IllegalArgumentException("ID черги не може бути порожнім");
        }
        queueRepository.findByIdAndIsActiveTrue(queueId)
                .orElseThrow(() -> new NoSuchResourceException("Чергу не знайдено"));

        List<QueuePlace> sortedPlaces = queuePlaceRepository.findAllByQueueIdOrdered(queueId);

        List<QueuePlaceResponse> responses = new ArrayList<>();
        for (int i = 0; i < sortedPlaces.size(); i++) {
            responses.add(queuePlaceMapper.toResponse(sortedPlaces.get(i), i));
        }
        return responses;
    }

    @Override
    @Transactional
    public QueuePlaceResponse callNext(Long ownerId, Long queueId) {
        if (ownerId == null || queueId == null) {
            throw new IllegalArgumentException("ID власника та черги не можуть бути порожніми");
        }
        userRepository.findByIdAndIsActiveTrue(ownerId)
                .orElseThrow(() -> new NoSuchResourceException("Користувача не знайдено"));

        Queue queue = queueRepository.findByIdAndIsActiveTrue(queueId)
                .orElseThrow(() -> new NoSuchResourceException("Чергу не знайдено"));

        if (!queue.getOwner().getId().equals(ownerId)) {
            throw new AccessDeniedException("Тільки власник черги може викликати наступного учасника");
        }

        QueuePlace firstPlace = queuePlaceRepository.findAllByQueueIdOrdered(queueId).stream()
                .min(Comparator.comparingInt(QueuePlace::getPosition))
                .orElseThrow(() -> new NoSuchResourceException("Черга порожня, викликати нікого"));

        QueuePlaceResponse response = queuePlaceMapper.toResponse(firstPlace, 0);
        queuePlaceRepository.delete(firstPlace);
        return response;
    }

    @Override
    @Transactional
    public void removeFromQueue(Long actorUserId, Long queueId, Long queuePlaceId) {
        if (actorUserId == null || queueId == null || queuePlaceId == null) {
            throw new IllegalArgumentException("ID користувача, черги та місця не можуть бути порожніми");
        }
        userRepository.findByIdAndIsActiveTrue(actorUserId)
                .orElseThrow(() -> new NoSuchResourceException("Користувача не знайдено"));

        Queue queue = queueRepository.findByIdAndIsActiveTrue(queueId)
                .orElseThrow(() -> new NoSuchResourceException("Чергу не знайдено"));

        QueuePlace place = queuePlaceRepository.findById(queuePlaceId)
                .filter(p -> p.getQueue().getId().equals(queueId))
                .orElseThrow(() -> new NoSuchResourceException("Місце в цій черзі не знайдено"));

        boolean isQueueOwner = queue.getOwner().getId().equals(actorUserId);
        boolean isPlaceOwner = place.getUser().getId().equals(actorUserId);
        if (!isQueueOwner && !isPlaceOwner) {
            throw new AccessDeniedException("Ви можете видалити тільки власне місце або керувати своєю чергою");
        }

        queuePlaceRepository.delete(place);
    }
}