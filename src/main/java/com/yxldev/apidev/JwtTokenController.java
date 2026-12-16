package com.yxldev.apidev;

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

@Slf4j
@Validated
@RestController
@RequiredArgsConstructor
public class JwtTokenController {

    private final ApiAuthService authService;
    
    @Operation(summary = "get the JWT token for testing",
            description = "API to call the JWT token generation and return token for testing purpose")
    @ApiResponses(value = {
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode="200", description="Successfully done.",
            content=@Content(mediaType = APPLICATION_JSON_VALUE, schema=@Schema(implementation = AccessTokenInfo.class),
                examples = @ExampleObject(value="{\"access_token\":\"1234-5678-0012\",\"expires_in\":3600,\"scope\":\"message\":\"token_type\":\"Bearer\"}"))),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode="400", description="The request has invalid value.",
                content=@Content(mediaType = APPLICATION_JSON_VALUE, schema=@Schema(implementation = AccessTokenInfo.class),
                    examples = @ExampleObject(value="{\"id\":\"1234-5678-0012\",\"status\":\"error\",\"response\":{\"message\":\"Invalid messageTemplateId: [xxx-xx-xxx]\"}}"))),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode="500", description="Internal server error.",
                content=@Content(mediaType = APPLICATION_JSON_VALUE, schema=@Schema(implementation = AccessTokenInfo.class),
                    examples = @ExampleObject(value="{\"id\":\"1234-5678-0012\",\"status\":\"error\",\"response\":{\"message\":\"Internal server error\"}}"))),
    })
    @PostMapping(value="/yxldev/mfa/v1/jwt-token-service")
    public ResponseEntity<AccessTokenInfo> generateJwtToken(@RequestHeader(APP_CODE)
                                                            @NotBlank(message="Exception at [App-Code]: must not be blank")
                                                            @Pattern(regexp=ALNUM_HYPHEN_UNDERSCORE, message="Exception at [App-Code]: Invalid value [${validatedValue}]") String appCode,
                                                            @Valid @RequestBody AuthRequestDto apiInput){
        log.info("Request success: {}", apiInput);
        return ResponseEntity.ok(authService.getToken(JWT_TOKEN_KEY, apiInput.getServiceType()));
    }

    @PostMapping(value="/yxldev/mfa/v1/test")
    public ResponseEntity<String> testApi(@RequestBody AuthRequestDto apiInput){
        log.info("Request success: {}", apiInput);
        return ResponseEntity.ok(authService.getToken(JWT_TOKEN_KEY, apiInput.getServiceType()).getAccessToken());
    }
}
