package com.yxldev.apidev.model.api.response;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class DummyResponseDto {

    private String status;
    private String message;
}