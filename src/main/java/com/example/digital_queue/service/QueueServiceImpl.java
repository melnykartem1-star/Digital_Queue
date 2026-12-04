package com.example.digital_queue.service;

import com.example.digital_queue.dto.PageResponse;
import com.example.digital_queue.dto.queue.QueuePatchRequest;
import com.example.digital_queue.dto.queue.QueueRequest;
import com.example.digital_queue.dto.queue.QueueResponse;
import com.example.digital_queue.entity.Queue;
import com.example.digital_queue.entity.User;
import com.example.digital_queue.exception.AccessDeniedException;
import com.example.digital_queue.exception.NoSuchResourceException;
import com.example.digital_queue.mapper.QueueMapper;
import com.example.digital_queue.repository.QueuePlaceRepository;
import com.example.digital_queue.repository.QueueRepository;
import com.example.digital_queue.repository.UserRepository;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.github.fge.jsonpatch.JsonPatch;
import jakarta.validation.Validator;
import com.github.fge.jsonpatch.JsonPatchException;
import com.github.fge.jsonpatch.mergepatch.JsonMergePatch;
import jakarta.validation.ConstraintViolation;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.util.Comparator;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class QueueServiceImpl implements QueueService{

    private final QueueRepository queueRepository;
    private final UserRepository userRepository;
    private final QueuePlaceRepository queuePlaceRepository;
    private final QueueMapper queueMapper;
    private final Validator validator;
    private final ObjectMapper patchObjectMapper;

    public QueueServiceImpl(QueueRepository queueRepository, UserRepository userRepository, QueuePlaceRepository queuePlaceRepository, QueueMapper queueMapper, Validator validator
    ) {
        this.queueRepository = queueRepository;
        this.userRepository = userRepository;
        this.queuePlaceRepository = queuePlaceRepository;
        this.queueMapper = queueMapper;
        this.validator = validator;
        this.patchObjectMapper = new ObjectMapper()
                .configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, true);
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
    public QueueResponse patchQueueWithJsonPatch(Long userId, Long queueId, String patchBody) {
        Queue queue = getOwnedQueue(userId, queueId);
        try {
            QueuePatchRequest currentState = new QueuePatchRequest(queue.getTitle(), queue.isClosed());
            JsonNode targetNode = patchObjectMapper.valueToTree(currentState);
            JsonNode patchNode = patchObjectMapper.readTree(patchBody);

            JsonPatch patch = JsonPatch.fromJson(patchNode);
            JsonNode patchedNode = patch.apply(targetNode);

            QueuePatchRequest patchedDto = patchObjectMapper.treeToValue(patchedNode, QueuePatchRequest.class);
            return applyPatchedDto(queue, patchedDto);
        } catch (JsonPatchException | IOException  e) {
            throw new IllegalArgumentException("Некоректний формат JSON Patch (RFC 6902): " + e.getMessage());
        }
    }

    @Override
    public QueueResponse patchQueueWithMergePatch(Long userId, Long queueId, String patchBody) {
        Queue queue = getOwnedQueue(userId, queueId);
        try {
            QueuePatchRequest currentState = new QueuePatchRequest(queue.getTitle(), queue.isClosed());
            JsonNode targetNode = patchObjectMapper.valueToTree(currentState);
            JsonNode patchNode = patchObjectMapper.readTree(patchBody);

            JsonMergePatch mergePatch = JsonMergePatch.fromJson(patchNode);
            JsonNode patchedNode = mergePatch.apply(targetNode);

            QueuePatchRequest patchedDto = patchObjectMapper.treeToValue(patchedNode, QueuePatchRequest.class);
            return applyPatchedDto(queue, patchedDto);
        } catch (JsonPatchException | JsonProcessingException e) {
            throw new IllegalArgumentException("Некоректний формат JSON Merge Patch (RFC 7386): " + e.getMessage());
        }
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
    public PageResponse<QueueResponse> getAllActiveQueues(String title, Long ownerId, Boolean isClosed, int page, int size, String sortBy, String direction
    ) {
        if (page < 0) {
            throw new IllegalArgumentException("Номер сторінки не може бути від'ємним");
        }
        if (size <= 0 || size > 100) {
            throw new IllegalArgumentException("Розмір сторінки має бути в межах від 1 до 100");
        }

        Comparator<Queue> comparator = resolveComparator(sortBy, direction);

        List<Queue> filtered = queueRepository.findAllActive().stream()
                .filter(q -> title == null || title.isBlank()
                        || q.getTitle().toLowerCase().contains(title.toLowerCase()))
                .filter(q -> ownerId == null || q.getOwnerId().equals(ownerId))
                .filter(q -> isClosed == null || q.isClosed() == isClosed)
                .sorted(comparator)
                .toList();

        long totalElements = filtered.size();
        int totalPages = (int) Math.ceil((double) totalElements / size);
        int fromIndex = page * size;

        List<QueueResponse> content;
        if (fromIndex >= totalElements) {
            content = List.of();
        } else {
            int toIndex = Math.min(fromIndex + size, (int) totalElements);
            content = filtered.subList(fromIndex, toIndex).stream()
                    .map(this::mapToQueueResponse)
                    .toList();
        }

        return new PageResponse<>(content, page, size, totalElements, totalPages);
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

    private Comparator<Queue> resolveComparator(String sortBy, String direction) {
        Comparator<Queue> comparator = switch (sortBy) {
            case "id" -> Comparator.comparing(Queue::getId);
            case "title" -> Comparator.comparing(Queue::getTitle, String.CASE_INSENSITIVE_ORDER);
            default -> throw new IllegalArgumentException("Непідтримуване поле сортування: " + sortBy + ". Доступні: id, title");
        };

        if ("desc".equalsIgnoreCase(direction)) {
            return comparator.reversed();
        }
        if (!"asc".equalsIgnoreCase(direction)) {
            throw new IllegalArgumentException("Некоректний напрямок сортування: " + direction + ". Доступні: asc, desc");
        }
        return comparator;
    }

    private QueueResponse applyPatchedDto(Queue queue, QueuePatchRequest patchedDto) {
        if (patchedDto == null) {
            throw new IllegalArgumentException("Тіло запиту не може бути порожнім");
        }
        Set<ConstraintViolation<QueuePatchRequest>> violations = validator.validate(patchedDto);
        if (!violations.isEmpty()) {
            String message = violations.stream()
                    .map(ConstraintViolation::getMessage)
                    .collect(Collectors.joining("; "));
            throw new IllegalArgumentException(message);
        }

        queue.setTitle(patchedDto.getTitle());
        queue.setClosed(patchedDto.getIsClosed());
        Queue savedQueue = queueRepository.save(queue);
        return mapToQueueResponse(savedQueue);
    }
}
