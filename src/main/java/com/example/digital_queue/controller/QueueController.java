package com.example.digital_queue.controller;

import com.example.digital_queue.dto.QueuePlaceRequest;
import com.example.digital_queue.dto.QueuePlaceResponse;
import com.example.digital_queue.dto.QueueRequest;
import com.example.digital_queue.exception.*;
import com.example.digital_queue.service.QueuePlaceService;
import com.example.digital_queue.service.QueueService;
import com.example.digital_queue.service.UserService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/queues")
public class QueueController {

    private final QueueService queueService;
    private final QueuePlaceService queuePlaceService;
    private final UserService userService;

    public QueueController(QueueService queueService,
                           QueuePlaceService queuePlaceService,
                           UserService userService) {
        this.queueService = queueService;
        this.queuePlaceService = queuePlaceService;
        this.userService = userService;
    }

    @GetMapping
    public String listQueues(Model model) {
        model.addAttribute("queues", queueService.getAllActiveQueues());
        model.addAttribute("users", userService.getAllActiveUsers());
        return "queues";
    }

    @PostMapping
    public String createQueue(@RequestParam(required = false) Long userId,
                              @ModelAttribute QueueRequest queueRequest,
                              RedirectAttributes redirectAttributes) {
        try {
            queueService.createQueue(userId, queueRequest);
            redirectAttributes.addFlashAttribute("successMessage", "Чергу успішно створено!");
        } catch (IllegalArgumentException | NoSuchResourceException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
        }
        return "redirect:/queues";
    }

    @GetMapping("/{id}")
    public String getQueueDetails(@PathVariable Long id, Model model) {
        model.addAttribute("queue", queueService.getQueueById(id));
        model.addAttribute("participants", queuePlaceService.getAllByQueueId(id));
        model.addAttribute("users", userService.getAllActiveUsers());
        return "queue-details";
    }

    @PostMapping("/{id}/update")
    public String updateQueue(@PathVariable Long id,
                              @RequestParam(required = false) Long userId,
                              @ModelAttribute QueueRequest queueRequest,
                              RedirectAttributes redirectAttributes) {
        try {
            queueService.updateQueue(userId, id, queueRequest);
            redirectAttributes.addFlashAttribute("successMessage", "Назву черги оновлено!");
        } catch (IllegalArgumentException | NoSuchResourceException | AccessDeniedException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
        }
        return "redirect:/queues/" + id;
    }

    @PostMapping("/{id}/close")
    public String closeQueue(@PathVariable Long id,
                             @RequestParam(required = false) Long userId,
                             RedirectAttributes redirectAttributes) {
        try {
            queueService.closeQueue(userId, id);
            redirectAttributes.addFlashAttribute("successMessage", "Запис у чергу закрито!");
        } catch (IllegalArgumentException | NoSuchResourceException | AccessDeniedException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
        }
        return "redirect:/queues/" + id;
    }

    @PostMapping("/{id}/delete")
    public String deleteQueue(@PathVariable Long id,
                              @RequestParam(required = false) Long userId,
                              RedirectAttributes redirectAttributes) {
        try {
            queueService.deleteQueueById(userId, id);
            redirectAttributes.addFlashAttribute("successMessage", "Чергу видалено!");
            return "redirect:/queues";
        } catch (IllegalArgumentException | NoSuchResourceException | AccessDeniedException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
            return "redirect:/queues/" + id;
        }
    }

    @PostMapping("/{id}/join")
    public String joinQueue(@PathVariable Long id,
                            @RequestParam(required = false) Long userId,
                            RedirectAttributes redirectAttributes) {
        try {
            QueuePlaceResponse place = queuePlaceService.joinQueue(new QueuePlaceRequest(userId, id));
            redirectAttributes.addFlashAttribute("successMessage",
                    "Ви успішно зайняли місце №" + place.position() + "!");
        } catch (IllegalArgumentException | NoSuchResourceException | QueueClosedException | AlreadyInQueueException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
        }
        return "redirect:/queues/" + id;
    }

    @PostMapping("/{id}/next")
    public String callNext(@PathVariable Long id,
                           @RequestParam(required = false) Long userId,
                           RedirectAttributes redirectAttributes) {
        try {
            QueuePlaceResponse called = queuePlaceService.callNext(userId, id);
            redirectAttributes.addFlashAttribute("successMessage",
                    "Викликано учасника: " + called.userName() + " (талон №" + called.position() + ")");
        } catch (IllegalArgumentException | NoSuchResourceException | AccessDeniedException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
        }
        return "redirect:/queues/" + id;
    }

    @PostMapping("/{queueId}/places/{placeId}/remove")
    public String removeParticipant(@PathVariable Long queueId,
                                    @PathVariable Long placeId,
                                    @RequestParam(required = false) Long userId,
                                    RedirectAttributes redirectAttributes) {
        try {
            queuePlaceService.removeFromQueue(userId, queueId, placeId);
            redirectAttributes.addFlashAttribute("successMessage", "Учасника видалено з черги!");
        } catch (IllegalArgumentException | NoSuchResourceException | AccessDeniedException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
        }
        return "redirect:/queues/" + queueId;
    }
}