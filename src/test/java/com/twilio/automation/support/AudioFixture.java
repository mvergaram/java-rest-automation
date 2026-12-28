package com.twilio.automation.support;

import com.fasterxml.jackson.core.type.TypeReference;
import com.twilio.automation.util.JsonUtil;

import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.util.List;

/**
 * One row of {@code src/test/resources/testdata/audio-fixtures.json}. Exactly one of
 * {@code audioRef} (an externally hosted URL, resolved via presign) or {@code sourceSid}
 * (an existing Twilio {@code RE…} Recording SID, used as-is) must be set — never both,
 * never neither. See {@code com.twilio.automation.media.MediaResolver}.
 */
public record AudioFixture(String id, String audioRef, String sourceSid, List<String> expectedOperators) {

    private static final String FIXTURES_RESOURCE = "/testdata/audio-fixtures.json";

    public static List<AudioFixture> loadAll() {
        try (InputStream in = AudioFixture.class.getResourceAsStream(FIXTURES_RESOURCE)) {
            if (in == null) {
                throw new IllegalStateException("Missing test resource: " + FIXTURES_RESOURCE);
            }
            List<AudioFixture> fixtures = JsonUtil.MAPPER.readValue(in, new TypeReference<List<AudioFixture>>() {});
            fixtures.forEach(AudioFixture::requireExactlyOneMediaSource);
            return fixtures;
        } catch (IOException e) {
            throw new UncheckedIOException("Unable to load audio fixtures from " + FIXTURES_RESOURCE, e);
        }
    }

    private static void requireExactlyOneMediaSource(AudioFixture fixture) {
        boolean hasAudioRef = fixture.audioRef() != null && !fixture.audioRef().isBlank();
        boolean hasSourceSid = fixture.sourceSid() != null && !fixture.sourceSid().isBlank();
        if (hasAudioRef == hasSourceSid) {
            throw new IllegalStateException(
                "Audio fixture '" + fixture.id() + "' must set exactly one of audioRef/sourceSid, "
                    + "got audioRef=" + fixture.audioRef() + ", sourceSid=" + fixture.sourceSid());
        }
    }

    @Override
    public String toString() {
        return id;
    }
}
