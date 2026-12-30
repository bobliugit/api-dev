package com.yxldev.apidev.controller;

import static com.yxldev.apidev.util.AppConstants.Regex.ALNUM_HYPHEN_UNDERSCORE;
import static org.springframework.http.MediaType.APPLICATION_JSON_VALUE;

import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.yxldev.apidev.model.api.input.AuthRequestDto;
import com.yxldev.apidev.model.token.AccessTokenInfo;
import com.yxldev.apidev.service.auth.ApiAuthService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import static com.yxldev.apidev.util.AppConstants.Authorization.JWT_TOKEN_KEY;
import static com.yxldev.apidev.util.AppConstants.HttpHeaderVars.APP_CODE;

import com.yxldev.apidev.model.api.input.DummyRequestDto;
import com.yxldev.apidev.model.api.response.DummyResponseDto;
 

@Slf4j
@Validated
@RestController
// @RequestMapping ("/yxldev") 
@RequiredArgsConstructor
public class JwtTokenController {
//inject ApiAuthService into JWTtoken

 // Spring injects this service for us (via Lombok's @RequiredArgsConstructor); it creates the tokens.
    private final ApiAuthService authService;

    // ---- Swagger/OpenAPI documentation only; none of this changes how the API behaves ----
    @Operation(summary = "get the JWT token for testing",                 // short title shown in Swagger UI
            description = "API to call the JWT token generation and return token for testing purpose") // longer explanation
    @ApiResponses(value = {                                               // list of documented responses
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode="200",                                           // documents the success case
            description="Successfully done.",
            content=@Content(mediaType = APPLICATION_JSON_VALUE,          // the response is JSON
                schema=@Schema(implementation = AccessTokenInfo.class),   // its shape matches AccessTokenInfo
                examples = @ExampleObject(value="{...}"))),               // sample JSON (this one is malformed: scope and message are mixed up)
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode="400",                                           // documents the bad-request case
            description="The request has invalid value.",
            content=@Content(mediaType = APPLICATION_JSON_VALUE,
                schema=@Schema(implementation = AccessTokenInfo.class),
                examples = @ExampleObject(value="{...}"))),               // sample error JSON
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode="500",                                           // documents the server-error case
            description="Internal server error.",
            content=@Content(mediaType = APPLICATION_JSON_VALUE,
                schema=@Schema(implementation = AccessTokenInfo.class),
                examples = @ExampleObject(value="{...}"))),               // sample error JSON
    })

    // ---- Endpoint 1: get a JWT token ----
    @PostMapping(value="/yxldev/mfa/v1/jwt-token-service")                  // answers POST requests to this URL
    public ResponseEntity<AccessTokenInfo> generateJwtToken(              // returns an HTTP response whose body is an AccessTokenInfo
            @RequestHeader(APP_CODE)                                      // reads the header whose name is stored in APP_CODE
            @NotBlank(message="Exception at [App-Code]: must not be blank") // header can't be empty or missing
            @Pattern(regexp=ALNUM_HYPHEN_UNDERSCORE,                      // header may only contain letters, digits, - and _
                     message="Exception at [App-Code]: Invalid value [${validatedValue}]") // error text; ${validatedValue} is the bad value
            String appCode,                                               // the header's value is stored in this variable
            @Valid @RequestBody AuthRequestDto apiInput){                 // turns the JSON body into an AuthRequestDto and validates it
        log.info("Request success: {}", apiInput);                        // prints the request to the server log (not sent to Postman)
        return ResponseEntity.ok(                                         // sends back 200 OK with this body...
                authService.getToken(JWT_TOKEN_KEY, apiInput.getServiceType())); // ...the token from the service, for the given serviceType
    }

    // ---- Endpoint 2: the existing test endpoint ----
    @PostMapping(value="/yxldev/mfa/v1/test")                             // answers POST requests to this URL
    public ResponseEntity<String> testApi(                                // returns a plain String in the response
            @RequestBody AuthRequestDto apiInput){                        // JSON body becomes an AuthRequestDto (no validation here)
        log.info("Request success: {}", apiInput);                        // logs the request on the server
        return ResponseEntity.ok(apiInput.getServiceType());              // returns 200 OK with the serviceType value as the body
    }

    // ---- Endpoint 3: YOUR new dummy API ----
    @PostMapping(value = "/yxldev/mfa/v1/dummy")                          // answers POST requests to this URL
    public ResponseEntity<DummyResponseDto> dummyApi(                     // returns a DummyResponseDto, which Spring converts to JSON
            @Valid @RequestBody DummyRequestDto apiInput) {               // JSON body becomes a DummyRequestDto; @Valid enforces @NotBlank on name
        log.info("Dummy request: {}", apiInput);                          // logs the request on the server
        return ResponseEntity.ok(                                         // sends back 200 OK with this body...
                new DummyResponseDto("success", "Hello, " + apiInput.getName() + "!")); // ...a new response object with status and message
    }
}
