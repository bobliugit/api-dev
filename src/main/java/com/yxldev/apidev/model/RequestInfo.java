package com.yxldev.apidev.model;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class RequestInfo {

    private String requestId;
    private String appCode;
}
