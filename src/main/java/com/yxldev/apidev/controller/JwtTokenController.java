package com.yxldev.apidev.controller;

import static com.yxldev.apidev.util.AppConstants.Regex.ALNUM_HYPHEN_UNDERSCORE;
// import static org.springframework.http.MediaType.APPLICATION_JSON_VALUE;

import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RestController;

import com.yxldev.apidev.model.api.input.AuthRequestDto;
import com.yxldev.apidev.model.token.AccessTokenInfo;

import io.swagger.v3.oas.annotations.Operation;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
// import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

// import static com.yxldev.apidev.util.AppConstants.Authorization.JWT_TOKEN_KEY;
import static com.yxldev.apidev.util.AppConstants.HttpHeaderVars.APP_CODE;

@Slf4j
@Validated
@RestController
// @RequiredArgsConstructor
public class JwtTokenController {

    
    @Operation(summary = "get the JWT token for testing",
            description = "API to call the JWT token generation and return token for testing purpose")
    @PostMapping(value="/yxldev/mfa/v1/jwt-token-service")
    public ResponseEntity<AccessTokenInfo> generateJwtToken(@RequestHeader(APP_CODE)
                                                            @NotBlank(message="Exception at [App-Code]: must not be blank")
                                                            @Pattern(regexp=ALNUM_HYPHEN_UNDERSCORE, message="Exception at [App-Code]: Invalid value [${validatedValue}]") String appCode,
                                                            @Valid @RequestBody AuthRequestDto apiInput){
        log.info("Request success: {}", apiInput);
        
        //TODO: update line 49 below 
        // to invoke ApiAuthService to generate JWT token and return the response
        return ResponseEntity.ok(AccessTokenInfo.builder().tokenType("test").build());
    }

    @PostMapping(value="/yxldev/mfa/v1/test")
    public ResponseEntity<String> testApi(@RequestBody AuthRequestDto apiInput){
        log.info("Request success: {}", apiInput);
        return ResponseEntity.ok("test api success");
    }
}
