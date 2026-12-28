package com.twilio.automation.model;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.Pattern;

/**
 * Exactly one of {@code mediaUrl} / {@code sourceSid} is populated — never both, never
 * neither — per the Channel object contract documented at
 * https://www.twilio.com/docs/conversation-intelligence-classic/api/transcript-resource#channel-object.
 * {@code @JsonInclude(NON_NULL)} keeps the unused field out of the serialized JSON.
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
public record MediaProperties(
    @JsonProperty("media_url") String mediaUrl,
    @JsonProperty("source_sid") @Pattern(regexp = "^RE[0-9a-f]{32}$") String sourceSid
) {

    public static MediaProperties fromUrl(String mediaUrl) {
        return new MediaProperties(mediaUrl, null);
    }

    public static MediaProperties fromSourceSid(String sourceSid) {
        return new MediaProperties(null, sourceSid);
    }
}
