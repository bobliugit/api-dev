package com.yxldev.apidev.validator;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

import org.springframework.stereotype.Component;

import com.yxldev.apidev.helper.ValidatorHelper;
import static com.yxldev.apidev.validator.ValidationType.WHITELISTED_COUNTRY;

import lombok.RequiredArgsConstructor;

@Component
@RequiredArgsConstructor
@SuppressWarnings("rawtypes")
public class ValidatorUtil {

    private final List<Validator> validatorList;
    private final ValidatorHelper ValidatorHelper;

    public void validateCustomData(Map<String,Set<String>> validationRulesMap, Map<String, String> additionalData) {
        Optional.ofNullable(validationRulesMap).ifPresent(ruleMap -> {
            ruleMap.forEach((propertyName, validationRules) -> {
                String propertyValue = additionalData.get(propertyName);
                Optional.ofNullable(validationRules).ifPresent(validationRuleSet -> {
                    validationRuleSet.forEach(validationRule -> {
                       getValidator(validationRule).validate(propertyName, propertyValue);
                    });
                });
            });
        });
    }

    
    private Validator getValidator(String validationRule) {
        return validatorList.stream()
                .filter(validator -> validator.isSupportedValidationType(validationRule))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("No validator found for validation rule: " + validationRule));
    }

    public void validatePhoneNumber(String phoneNumber, String countryAbbrCode) {
        
        if(!ValidatorHelper.isNorthAmericanPhoneNumber(phoneNumber)) 
            getValidator(WHITELISTED_COUNTRY.toString()).validate(phoneNumber, countryAbbrCode);
        
    }
}
