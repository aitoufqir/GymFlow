package ma.gymflow.utils;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.Test;

class PasswordUtilTest {
    @Test void verifiesDemoHashWithoutAcceptingWrongPassword() {
        String stored = "120000:Q2FtcHVzRmxvd1NhbHQwMQ==:NqlrfD6xzwN8WGQZ5DaE9NmviVJpuXjiuTCMXbthX/g=";
        assertTrue(PasswordUtil.verify("Campus@2025", stored));
        assertFalse(PasswordUtil.verify("wrong-password", stored));
    }

    @Test void generatedHashesIncludeASaltAndVerify() {
        String stored = PasswordUtil.hash("un-mot-de-passe-test");
        assertTrue(PasswordUtil.verify("un-mot-de-passe-test", stored));
        assertFalse(PasswordUtil.verify("autre-mot-de-passe", stored));
    }
}
