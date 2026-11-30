package com.yxldev.apidev.model.consumer;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 *  Cisco Webex SMS CPM (client preference management)
 *  Consent
 */
@Data
@Builder(toBuilder = true)
@AllArgsConstructor
@NoArgsConstructor
public class Consent {

    private String Channel;
    private String address;
    private boolean consent;
    private String reason;
    private String expires;
    private Metadata metadata;
    private String lastUpdated;

    @Data
    @Builder
    @AllArgsConstructor
    @NoArgsConstructor
    public static class Metadata{
        private String keyword;
        private String campaign;
        private String source;
        private String messageBody;
    }
}
