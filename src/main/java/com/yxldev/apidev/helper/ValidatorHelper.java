package com.yxldev.apidev.helper;

import com.yxldev.apidev.config.properties.ApiClientProperties;
import com.yxldev.apidev.util.StringUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import static com.yxldev.apidev.util.AppConstants.Letters.PLUS;
import static com.yxldev.apidev.util.AppConstants.NORTH_AMERICA_CODE;

@Slf4j
@Component
@RequiredArgsConstructor
public class ValidatorHelper {

    private final ApiClientProperties apiClientProperties;

    public boolean isCanadianPhone(String phNumber){
        if(!isNorthAmericanPhoneNumber(phNumber))
            return false;

        String cleanPhNumber = StringUtil.cleanPhoneNumber(phNumber);
        String areaCode = cleanPhNumber.charAt(0)==NORTH_AMERICA_CODE ? cleanPhNumber.substring(1, 4) : cleanPhNumber.substring(0, 3);
        return apiClientProperties.getCanadaAreaCodes().contains(areaCode);
    }

    public boolean isNorthAmericanPhoneNumber(String input){
        return !(input.startsWith(PLUS) && input.charAt(1)!=NORTH_AMERICA_CODE);
    }
}
