package com.reliaquest.api.validation;

/**
 * Generic interface for validating objects.
 *
 * @param <T> the type of object to validate
 */
@FunctionalInterface
public interface Validator<T> {

    /**
     * Validates the given item.
     *
     * @param item the item to validate
     * @return true if the item is valid, false otherwise
     */
    boolean isValid(T item);
}
