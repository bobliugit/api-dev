package com.yxldev.apidev.model.consumer;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Map;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class Subscriber {

    /**
     * Specifies the mobile number used as the unique identifier for that record
     */
    @JsonProperty("MobileNumber")
    private String mobileNumber;

    /**
     * Specifies the SubscriberKey value used as the unique identifier for that record
     */
    @JsonProperty("SubscriberKey")
    private String subscriberKey;

    /**
     * Set real-time attributes for individual personalization strings, per subscribers.
     * The subscriber attribute must match the attribute string in the message.
     * You can pass attributes that are not used as attributes in the message into the SMS send log.
     */
    @JsonProperty("Attributes")
    private Map<String,String> attributes;

}
