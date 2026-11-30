package com.yxldev.apidev.validator.rules;

import java.math.BigDecimal;

import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Component;

import com.yxldev.apidev.exception.InvalidInputException;
import com.yxldev.apidev.validator.ValidationType;
import com.yxldev.apidev.validator.Validator;

import lombok.NoArgsConstructor;


@Component
@NoArgsConstructor
public class NumericValidator implements Validator<String> {

    @Override
    public void validate(String input) {

        if (StringUtils.isNotBlank(input)) {
            try{
                new BigDecimal(input);
            } catch (NumberFormatException e) {
                throw new InvalidInputException(String.format("[%s] is not a valid numeric value", input), e);
            }
        }
    }

    @Override
    public boolean isSupportedValidationType(String validationType) {
        return ValidationType.NUMERIC.toString().equalsIgnoreCase(validationType);
    }
}
