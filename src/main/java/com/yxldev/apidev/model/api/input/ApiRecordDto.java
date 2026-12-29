package com.yxldev.apidev.model.api.input;

import java.util.Map;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@Builder(toBuilder = true)
@AllArgsConstructor
@NoArgsConstructor
public class ApiRecordDto {

    @NotBlank(message="recordType cannot be blank")
    private String recordType;

    @NotNull(message="Request body cannot be null")
    private Map<String, Object> requestBody;
    
}