package com.nalutbae.demo.exception;

/**
 * 엔티티를 찾을 수 없을 때 발생하는 예외.
 */
public class EntityNotFoundException extends RuntimeException {

    public EntityNotFoundException(String entity, Long id) {
        super(String.format("%s not found with id: %d", entity, id));
    }

    public EntityNotFoundException(String message) {
        super(message);
    }
}