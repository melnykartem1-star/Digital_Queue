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

        User user = userRepository.findById(request.userId());
        if (user == null) {
            throw new NoSuchResourceException("Користувача не знайдено");
        }

        Queue queue = queueRepository.findById(request.queueId());
        if (queue == null) {
            throw new NoSuchResourceException("Чергу не знайдено");
        }

        if (queue.isClosed()) {
            throw new QueueClosedException("Запис у цю чергу вже закрито");
        }

        QueuePlace existingPlace = queuePlaceRepository.findByQueueIdAndUserId(request.queueId(), request.userId());
        if (existingPlace != null) {
            throw new AlreadyInQueueException("Користувач уже стоїть у цій черзі");
        }

        List<QueuePlace> currentPlaces = queuePlaceRepository.findAllByQueueId(request.queueId());
        int peopleAhead = currentPlaces.size();
        int nextPosition = currentPlaces.stream()
                .mapToInt(QueuePlace::getPosition)
                .max()
                .orElse(0) + 1;

        QueuePlace newPlace = queuePlaceMapper.toEntity(request, nextPosition);
        Long generatedId = queuePlaceRepository.create(newPlace);
        newPlace.setId(generatedId);
        return queuePlaceMapper.toResponse(newPlace, user.getName(), queue.getTitle(), peopleAhead);
    }

    @Override
    @Transactional
    public List<QueuePlaceResponse> joinQueueBatch(Long queueId, List<Long> userIds) {
        if (queueId == null || userIds == null || userIds.isEmpty()) {
            throw new IllegalArgumentException("ID черги та список користувачів не можуть бути порожніми");
        }

        Queue queue = queueRepository.findById(queueId);
        if (queue == null) {
            throw new NoSuchResourceException("Чергу не знайдено");
        }

        if (queue.isClosed()) {
            throw new QueueClosedException("Запис у цю чергу вже закрито");
        }

        List<QueuePlace> currentPlaces = queuePlaceRepository.findAllByQueueId(queueId);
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
            User user = userRepository.findById(userId);
            if (user == null) {
                throw new NoSuchResourceException("Користувача з ID=" + userId + " не знайдено. Транзакцію скасовано");
            }
            if (queuePlaceRepository.findByQueueIdAndUserId(queueId, userId) != null) {
                throw new AlreadyInQueueException("Користувач з ID=" + userId + " вже стоїть у цій черзі. Транзакцію скасовано");
            }

            QueuePlace place = new QueuePlace(nextPosition++, userId, queueId);
            Long generatedId = queuePlaceRepository.create(place);
            place.setId(generatedId);
            responses.add(queuePlaceMapper.toResponse(place, user.getName(), queue.getTitle(), peopleAhead++));
        }

        return responses;
    }

    @Override
    public List<QueuePlaceResponse> getAllByQueueId(Long queueId) {
        if (queueId == null) {
            throw new IllegalArgumentException("ID черги не може бути порожнім");
        }
        Queue queue = queueRepository.findById(queueId);
        if (queue == null) {
            throw new NoSuchResourceException("Чергу не знайдено");
        }

        List<QueuePlace> sortedPlaces = queuePlaceRepository.findAllByQueueId(queueId).stream()
                .sorted(Comparator.comparingInt(QueuePlace::getPosition))
                .toList();

        List<QueuePlaceResponse> responses = new ArrayList<>();
        for (int i = 0; i < sortedPlaces.size(); i++) {
            QueuePlace place = sortedPlaces.get(i);
            responses.add(mapToResponse(place, queue.getTitle(), i));
        }
        return responses;
    }

    @Override
    @Transactional
    public QueuePlaceResponse callNext(Long ownerId, Long queueId) {
        if (ownerId == null || queueId == null) {
            throw new IllegalArgumentException("ID власника та черги не можуть бути порожніми");
        }
        User owner = userRepository.findById(ownerId);
        if (owner == null) {
            throw new NoSuchResourceException("Користувача не знайдено");
        }
        Queue queue = queueRepository.findById(queueId);
        if (queue == null) {
            throw new NoSuchResourceException("Чергу не знайдено");
        }
        if (!queue.getOwnerId().equals(ownerId)) {
            throw new AccessDeniedException("Тільки власник черги може викликати наступного учасника");
        }

        QueuePlace firstPlace = queuePlaceRepository.findAllByQueueId(queueId).stream()
                .min(Comparator.comparingInt(QueuePlace::getPosition))
                .orElseThrow(() -> new NoSuchResourceException("Черга порожня, викликати нікого"));

        queuePlaceRepository.deleteById(firstPlace.getId());
        return mapToResponse(firstPlace, queue.getTitle(), 0);
    }

    @Override
    @Transactional
    public void removeFromQueue(Long actorUserId, Long queueId, Long queuePlaceId) {
        if (actorUserId == null || queueId == null || queuePlaceId == null) {
            throw new IllegalArgumentException("ID користувача, черги та місця не можуть бути порожніми");
        }
        User actor = userRepository.findById(actorUserId);
        if (actor == null) {
            throw new NoSuchResourceException("Користувача не знайдено");
        }
        Queue queue = queueRepository.findById(queueId);
        if (queue == null) {
            throw new NoSuchResourceException("Чергу не знайдено");
        }
        QueuePlace place = queuePlaceRepository.findById(queuePlaceId);
        if (place == null || !place.getQueueId().equals(queueId)) {
            throw new NoSuchResourceException("Місце в цій черзі не знайдено");
        }

        boolean isQueueOwner = queue.getOwnerId().equals(actorUserId);
        boolean isPlaceOwner = place.getUserId().equals(actorUserId);
        if (!isQueueOwner && !isPlaceOwner) {
            throw new AccessDeniedException("Ви можете видалити тільки власне місце або керувати своєю чергою");
        }

        queuePlaceRepository.deleteById(queuePlaceId);
    }

    private QueuePlaceResponse mapToResponse(QueuePlace place, String queueTitle, int peopleAhead) {
        User user = userRepository.findById(place.getUserId());
        String userName = (user != null) ? user.getName() : "Видалений користувач";
        return queuePlaceMapper.toResponse(place, userName, queueTitle, peopleAhead);
    }
}
