package com.yxldev.apidev.controller;

import java.time.Instant;

import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import com.yxldev.apidev.document.ApiRecord;
import com.yxldev.apidev.model.api.input.ApiRecordDto;
import com.yxldev.apidev.service.auth.RecordPersistenceService;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Validated
@RestController
@RequiredArgsConstructor
public class ApiRequestController {

    private final RecordPersistenceService recordService;

    @PostMapping(value="/yxldev/mfa/v1/api-record-test")
    public ResponseEntity<String> testApi(@RequestBody ApiRecordDto apiInput){
        log.info("get the Request of ApiRecordDto: {}", apiInput);
        ApiRecord apiRecordInput = mapToApiRecord(apiInput);
        ApiRecord savedApiRecord = recordService.saveRecord(apiRecordInput);

        if(savedApiRecord == null) 
            return ResponseEntity.status(500).body("Failed to save the API record");
        
        return ResponseEntity.ok("successfully save the api record into mongodb. record id: " + savedApiRecord.getId());
    }

    private ApiRecord mapToApiRecord(ApiRecordDto apiRecordDto) {
        return ApiRecord.builder()
                .recordType(apiRecordDto.getRecordType())
                .requestBody(apiRecordDto.getRequestBody())
                .createdTimestamp(Instant.now())
                .build();
    }

}