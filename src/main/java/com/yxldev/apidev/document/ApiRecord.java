package com.yxldev.apidev.document;

import java.time.Instant;
import java.util.Map;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Document(collection = "api_record")
public class ApiRecord {
    
    @Id
    private String id;

    private String appCode;

    @NotBlank
    private String recordType;

    @NotNull
    private Map<String, Object> requestBody;

    @NotNull(message="createdTimestamp cannot be null")
    private Instant createdTimestamp;
}
