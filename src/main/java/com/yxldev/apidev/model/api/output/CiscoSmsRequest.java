package com.yxldev.apidev.model.api.output;

import com.fasterxml.jackson.annotation.JsonInclude;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;
import java.util.Set;

@Data
@Builder(toBuilder = true)
@AllArgsConstructor
@NoArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class CiscoSmsRequest {

    @NotBlank
    private String channel;

    @NotBlank
    private String from;

    @NotNull
    private List<SmsTo> to;

    @NotNull
    private SmsContent content;

    @Data
    @Builder
    @AllArgsConstructor
    @NoArgsConstructor
    public static class SmsTo{
        private Set<String> msisdn;
        private String correlationId;
    }

    @Data
    @Builder
    @AllArgsConstructor
    @NoArgsConstructor
    public static class SmsContent{
        private String type;
        private String text;
    }
}
