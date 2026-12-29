package com.yxldev.apidev.repository;

import com.yxldev.apidev.document.ApiRecord;
import jakarta.validation.constraints.NotNull;
import org.springframework.stereotype.Repository;
import org.springframework.data.mongodb.repository.MongoRepository;

@Repository
public interface ApiRecordRepository extends MongoRepository<ApiRecord, String> {

    @SuppressWarnings("unchecked")
    ApiRecord save(@NotNull ApiRecord apiRecord);

}
