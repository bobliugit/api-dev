package com.yxldev.apidev.validator.rules;

import static com.yxldev.apidev.util.AppConstants.Regex.DIGITAL_PATTERN;

import org.springframework.stereotype.Component;
import com.yxldev.apidev.exception.InvalidInputException;
import com.yxldev.apidev.validator.ValidationType;
import com.yxldev.apidev.validator.Validator;

import io.micrometer.common.util.StringUtils;
import lombok.NoArgsConstructor;

@NoArgsConstructor
@Component
public class IntegerValidator implements Validator<String> {

    @Override
    public void validate(String input) {
        if(StringUtils.isNotBlank(input)){
            if(!input.matches(DIGITAL_PATTERN))
                throw new InvalidInputException("Invalid integer input: " + input);
        }
    }

    @Override
    public boolean isSupportedValidationType(String validationType) {
        return ValidationType.INTEGER.toString().equalsIgnoreCase(validationType);
    }
}
