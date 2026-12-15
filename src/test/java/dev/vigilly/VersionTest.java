package dev.vigilly;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

import org.junit.jupiter.api.Test;

class VersionTest {

    @Test
    void clientVersionMatchesThePublishedVersion() {
        // Set by Gradle from version.txt, which release-please bumps together with Vigilly.VERSION.
        final String buildVersion = System.getProperty("vigilly.buildVersion");
        assertNotNull(buildVersion, "run the tests through Gradle so vigilly.buildVersion is set");
        assertEquals(
                buildVersion,
                Vigilly.VERSION,
                "Vigilly.VERSION (reported as the client version) must match version.txt");
    }
}
