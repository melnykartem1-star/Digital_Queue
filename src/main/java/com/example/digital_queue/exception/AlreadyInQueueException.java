package com.example.digital_queue.exception;

public class AlreadyInQueueException extends RuntimeException {
    public AlreadyInQueueException(String message) {
        super(message);
    }
}
