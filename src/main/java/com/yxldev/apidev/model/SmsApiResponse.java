package com.yxldev.apidev.model;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import io.micrometer.common.util.StringUtils;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Map;

import static com.yxldev.apidev.util.AppConstants.EMPTY;

@Data
@Builder(toBuilder = true)
@NoArgsConstructor
@AllArgsConstructor
public class SmsApiResponse {
    @Builder.Default
    @Schema(description = "The Trace_Id comes from input API header, either x-vcap-request-id, or trace_id, or UUID generated", type="String")
    private String id = EMPTY;

    @JsonInclude(JsonInclude.Include.NON_NULL)
    private String status = null;

    @JsonProperty("response")
    @Builder.Default
    @Schema(description = "The response from SmsService. Empty when the origin is the app itself.", type="Object")
    private Map<String,String> response = null;

    public static SmsApiResponse of(String id, String status, String msg){
        String responseMessge = StringUtils.isBlank(msg) ? "Request successfully received" : msg;

        return SmsApiResponse.builder()
                .id(id)
                .status(status)
                .response(Map.of("message", responseMessge))
                .build();
    }

    public static SmsApiResponse ofError(String id, String status, String errMessage){
        return of(id, status, errMessage);
    }
}
