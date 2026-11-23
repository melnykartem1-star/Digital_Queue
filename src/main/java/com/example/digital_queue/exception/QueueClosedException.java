package com.example.digital_queue.exception;

public class QueueClosedException extends RuntimeException {
    public QueueClosedException(String message) {
        super(message);
    }
}
