package com.yxldev.apidev.validator;

import com.yxldev.apidev.exception.InvalidInputException;

public interface Validator<T> {

    void validate(T input);

    default void validate(String propertyName, T value) {
        try{
            validate(value);
        } catch (Exception ex) {
            throw new InvalidInputException(
                String.format("Invalid value for [%s] - [%s]", propertyName, ex.getMessage()));
        }
    }

    boolean isSupportedValidationType(String validationType);
}
