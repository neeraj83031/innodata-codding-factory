package com.innodata.factory;

import org.junit.jupiter.api.Test;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;

public class AppTest {

    @Test
    public void testHardFeature_TokenBucketRefillAndCap() {
        Main.TokenBucketLimiter limiter = new Main.TokenBucketLimiter(2, 1.0);
        assertTrue(limiter.allowRequest("user1", 1000));
        assertTrue(limiter.allowRequest("user1", 1000));
        assertFalse(limiter.allowRequest("user1", 1500));
        assertTrue(limiter.allowRequest("user1", 2000));
        assertTrue(limiter.allowRequest("user2", 2000));
    }

    @Test
    public void testHardFeature_TokenBucketEdgeCases() {
        assertThrows(IllegalArgumentException.class, () -> new Main.TokenBucketLimiter(0, 5.0));
        Main.TokenBucketLimiter limiter = new Main.TokenBucketLimiter(2, 10.0);
        assertThrows(IllegalArgumentException.class, () -> limiter.allowRequest("", 1000));
        assertTrue(limiter.allowRequest("user1", 5000));
        assertTrue(limiter.allowRequest("user1", 5000));
        assertFalse(limiter.allowRequest("user1", 5000));
    }

    @Test
    public void testFeature1_DiscountCalculation() {
        assertEquals(800.0, Main.calculateDiscountedPrice(1000.0, "HACK20"), 0.01);
        assertEquals(800.0, Main.calculateDiscountedPrice(1000.0, "hack20"), 0.01);
        assertEquals(1000.0, Main.calculateDiscountedPrice(1000.0, "NONE"), 0.01);
        assertThrows(IllegalArgumentException.class, () -> Main.calculateDiscountedPrice(-10.0, "HACK20"));
    }

    @Test
    public void testFeature3_UsernameSanitization() {
        assertEquals("neeraj_dev", Main.sanitizeUsername("  neeraj_dev!@#  "));
        assertEquals("", Main.sanitizeUsername(null));
    }

    @Test
    public void testRegression_ExistingTaxEngine() {
        assertEquals(180.0, Main.calculateTax(1000.0), 0.01);
    }

    @Test
    public void testTaskSuiteAndPatchesGeneration() {
        List<Main.TaskPackage> suite = Main.generateTaskSuite();
        assertEquals(3, suite.size());
        assertEquals("HARD", suite.get(0).difficulty);
        assertTrue(suite.get(0).referencePatch.contains("--- a/"));
    }
}