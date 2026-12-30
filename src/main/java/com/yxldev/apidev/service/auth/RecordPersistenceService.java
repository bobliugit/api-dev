package com.yxldev.apidev.service.auth;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.yxldev.apidev.document.ApiRecord;
import com.yxldev.apidev.repository.ApiRecordRepository;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
@RequiredArgsConstructor
public class RecordPersistenceService {

    private final ApiRecordRepository apiRecordRepository;

    @Transactional
    public ApiRecord saveRecord(ApiRecord apiRecord) {
        try {
            ApiRecord record = apiRecordRepository.save(apiRecord);

            if(record == null || record.getId() == null) 
                throw new Exception("Null record/record.id returned");


            log.info("Mongodb saved API record: {}", apiRecord);
            return record;
        } catch (Exception e) {
            log.error("Failed to save API record: {}", apiRecord, e);
            return null;
        }
    }
}