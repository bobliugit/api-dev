package com.yxldev.apidev.util;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;

public class AppConstants {

    public static final String QUEUED = "queued";
    public static final String EMPTY = "";
    public static final String REQUEST_INFO = "requestInfo";
    public static final String SECURITY_SCHEME_NAME = "basicAuth";
    public static final String ERROR = "error";
    public static final String PRODUCTION = "prod";
    public static final String INVALID = "invalid";
    public static final String SMS_SERVICE = "sms-service";
    public static final String RCS_CAPABLE = "rcs-capable";
    public static final String SINCH_SERVICE = "sinchService";
    public static final Character NORTH_AMERICA_CODE = '1';
    public static final String ERROR_RETRY_WHITELISTED_COUNTRIES = "The whitelisted country codes of SmsService is blank in app_config.";

    @NoArgsConstructor(access= AccessLevel.PRIVATE)
    public static class Authorization{
        public static final String CLIENT_ID = "client_id";
        public static final String CLIENT_SECRET = "client_secret";
        public static final String GRANTY_TYPE = "grant_type";
        public static final String CLIENT_CREDENTIALS = "client_credentials";
        public static final String ALGORITHM = "alg";
        public static final String TYPE = "typ";
        public static final String ISSUER = "iss";
        public static final String JWT_TOKEN_KEY = "jwtToken";
        public static final String SINCH_TOKEN_KEY = "sinchToken";
        public static final String PING_FED_TOKEN_KEY = "pingFedToken";
    }


    @NoArgsConstructor(access= AccessLevel.PRIVATE)
    public static class CacheNames{
        public static final String APP_CONFIG = "app-config";
        public static final String MESSAGE_TEMPLATE = "sms-message-template";
    }

    @NoArgsConstructor(access= AccessLevel.PRIVATE)
    public static class Regex{
        public static final String CN_CERTIFICATE_PRINCIPAL = "CN=(.*)?(?:,|$)";
        public static final String ALNUM_HYPHEN_UNDERSCORE = "^[a-zA-Z0-9_\\-]+$";
        public static final String DIGITAL_PATTERN = "[0-9]+";
        public static final String ZEROS_FOLLOWING_PLUS = "\\+(0+)";
        public static final String NON_DIGIT = "\\D";
        public static final String TEXT_INSIDE_PARENTHESES = "\\((.*?)\\)";
        public static final String SERVER_RESPONSE_HTTP_STATUS = "HTTP response code: (.*?)(.*)";
        public static final String HTML_TAG_REGEX = "<(\"[^\"]*\"|'[^']*'|[^'\">])*>";
        public static final String CURRENCY_CODE = "^[A-Z]{3}$";
        public static final String BLANKABLE_COUNTRY_CODE = "^$|^[A-z]{2}$";
        public static final String BLANKABLE_UTC_TIME_PATTERN = "^$|^(\\d{4}-[0-1]\\d-[0-3]\\dT[0-2]\\d:[0-5]\\d:[0-5]\\d{1}:[0-5]\\d{1}Z|null)$";
        public static final String BLANKABLE_ALUNM_HYPHEN_UNDERSCORE = "^$|\\s+|^[a-zA-Z0-9_\\-]+$";
        public static final String BLANKABLE_ALUNM_HYPHEN_UNDERSCORE_PLUS = "^$|\\s+|^\\+?[a-zA-Z0-9_\\-]+$";
        public static final String BLANKABLE_MFA_PH_NUMBER = "^$|\\s+|^\\+\\d{1,3}-\\d+$|^(1|\\+1)?\\d{3}-?\\d{7}\\+0+)?$";
        public static final String CREDENTIAL_SERVICE_TYPE_REX = "^[a-zA-Z\\-]{2,8}(?!)(service)$";
    }

    @NoArgsConstructor(access= AccessLevel.PRIVATE)
    public static class HttpHeaderVars {
        public static final String TRACE_ID = "Trace_Id";
        public static final String APP_CODE = "App-Code";
        public static final String AUTH_TOKEN = "Token";
        public static final String PROFILE_KEY = "ProfileKey";
        public static final String TEST_SINCH = "TestSinch";
    }


    @NoArgsConstructor(access= AccessLevel.PRIVATE)
    public static class Letters{
        public static final String HYPHEN = "-";
        public static final String PLUS = "+";
        public static final String FRENCH_LANG = "Fr";
        public static final String EUR_SYMBOL = "€";
        public static final String COMMA = ",";
        public static final String DOT = ".";
        public static final String SEMI_COLON = ";";
        public static final Character SPACE_CHAR = ' ';
        public static final Character COMMA_CHAR = ',';
    }

    @NoArgsConstructor(access= AccessLevel.PRIVATE)
    public static class EnvironmentProfile{
        public static final String LOCAL = "local";
        public static final String DEV = "dev";
        public static final String QAT = "qat";
        public static final String UAT = "uat";
        public static final String TEST = "test";
        public static final String PROD = "prod";
    }

}
