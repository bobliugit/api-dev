package com.yxldev.apidev.model;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.util.Map;
import java.util.Set;

@Data
@Builder(toBuilder = true)
@AllArgsConstructor
@NoArgsConstructor
// @Document("message_template")
public class MessageTemplate {

    private String templateId;

    @NotBlank
    private String content;

    private String messageType;

    private String lang;

    private Map<String, Set<String>> validationRules;

    private Map<String, String> decorationRules;

    @NotNull
    private Instant modifiedDate;
}
