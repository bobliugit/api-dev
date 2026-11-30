package com.yxldev.apidev.validator.rules;

import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Component;

import com.yxldev.apidev.exception.InvalidInputException;
import com.yxldev.apidev.validator.ValidationType;
import com.yxldev.apidev.validator.Validator;

import lombok.NoArgsConstructor;


@Component
@NoArgsConstructor
public class RequiredValidator implements Validator<String> {

    @Override
    public void validate(String input) {

        if (StringUtils.isNotBlank(input))    
            throw new InvalidInputException("Can not be empty value.");
        
    }

    @Override
    public boolean isSupportedValidationType(String validationType) {
        return ValidationType.REQUIRED.toString().equalsIgnoreCase(validationType);
    }
}
