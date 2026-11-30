package com.yxldev.apidev.util;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import org.apache.commons.lang3.StringUtils;

import java.util.Objects;
import java.util.Optional;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import static com.yxldev.apidev.util.AppConstants.EMPTY;
import static com.yxldev.apidev.util.AppConstants.Regex.HTML_TAG_REGEX;

@NoArgsConstructor(access = AccessLevel.PRIVATE)
public class StringUtil {


    public static String maskPhoneNumber(String phNumber) {
        String maskedPhoneNumber = "Empty phone number";
        if (StringUtils.isNotBlank(phNumber)) {
            maskedPhoneNumber = (phNumber.length()<12) ? 
                phNumber.substring(0, 2) + "****" + phNumber.substring(6) : 
                phNumber.substring(0, 3) + "****" + phNumber.substring(7);
        }
        return maskedPhoneNumber;
    }

    public static String cleanPhoneNumber(String phNumber){
        return phNumber.replaceAll("\\+|\\-|\\s", EMPTY);
    }

    public static String removeBefore(String input, String startWith){
        return Optional.ofNullable(input)
                .filter(value -> isRemovableFlag(value, startWith))
                .map(value -> value.substring(value.indexOf(startWith)))
                .orElse(input);
    }

    private static boolean isRemovableFlag(String value, String startWith){
        return value.indexOf(startWith) > 0;
    }

    public static String removeAfter(String input, String startWith){
        return Optional.ofNullable(input)
                .map(value -> value.substring(0, getZeroDefaultIndex(value, startWith)))
                .orElse(input);
    }

    private static int getZeroDefaultIndex(String value, String startWith){
        final int index = value.indexOf(startWith);
        return index < 0 ? value.length() : index;
    }

    public static String removeJsonUrlMessage(String input){
        return Optional.ofNullable(input)
                .map(value -> cleanInvalidInputMessage(input))
                .orElse(null);
    }

    private static String cleanInvalidInputMessage(String input){
        return (input.indexOf("JSON parse error:")>0 && input.indexOf("problem:")>0) ? "Invalid input" : input;
    }

    public static String toErrorMapStr(String responseMessge){
        String respMsg = responseMessge;
        if(responseMessge.indexOf('{')!=0 && responseMessge.indexOf('[')!=0){
            respMsg = responseMessge.replace("\"", "\\\"");
        }
        return respMsg;
    }

    public static Optional<String> extract(String text, String regex){
        final Matcher matcher = getMatcher(text, regex);
        if(matcher.find())
            return Optional.of(matcher.group(1));

        return Optional.empty();
    }

    private static Matcher getMatcher(String text, String regex){
        Objects.requireNonNull(regex, "Regular expression input is required.");
        return Pattern.compile(regex).matcher(StringUtils.defaultString(text));
    }

    public static String simplifyUndeclaredErrorMessage(String input){
        if(input.indexOf("CaseException")>0)
            return "Failed to case data. Please check data type.";
        return "UndeclaredThrowableException. Please check data type.";
    }

    public static boolean containsHtml(String input) {
        return containsRegex(input, HTML_TAG_REGEX);
    }

    public static boolean containsRegex(String input, String regex) {
        return getMatcher(input, "^(.*)?" + regex + "(.*)?$").matches();
    }

    
    
}
