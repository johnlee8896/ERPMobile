package com.chinashb.www.mobileerp.commonactivity;

import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;

public class ScanKeyBufferTest {
    @Test
    public void returnsOneSampleAtEnterAndKeepsOriginalCase() {
        ScanKeyBuffer buffer = new ScanKeyBuffer();
        String sample = "VG/Ab-z_9";
        for (int i = 0; i < sample.length(); i++) {
            buffer.append(sample.charAt(i), 100 + 150L * i);
        }
        ScanKeyBuffer.Scan scan = buffer.finish(1500);
        assertEquals(sample, scan.text);
        assertEquals(1200L, scan.durationMs);
        assertEquals(150L, scan.maxGapMs);
        assertEquals(200L, scan.terminatorGapMs);
        assertNull(buffer.finish(1510));
    }

    @Test
    public void measuresSlowHidAndLowDispatchSeparately() {
        ScanKeyBuffer buffer = new ScanKeyBuffer();
        buffer.append('A', 100);
        buffer.append('b', 110);
        buffer.append('/', 460);
        ScanKeyBuffer.Scan scan = buffer.finish(475);
        assertEquals("Ab/", scan.text);
        assertEquals(360L, scan.durationMs);
        assertEquals(350L, scan.maxGapMs);
        assertEquals(15L, scan.terminatorGapMs);
    }

    @Test
    public void doesNotMergeStalePartialCodeIntoNextScan() {
        ScanKeyBuffer buffer = new ScanKeyBuffer();
        buffer.append('X', 10);
        buffer.append('A', 3000);
        assertEquals("A", buffer.finish(3010).text);
        buffer.append('B', 4000);
        assertNull(buffer.finish(6000));
    }

    @Test
    public void overlongCodeDoesNotReturnTruncatedScan() {
        ScanKeyBuffer buffer = new ScanKeyBuffer();
        for (int i = 0; i <= ScanKeyBuffer.MAX_CHARS; i++) {
            buffer.append('A', i);
        }
        assertNull(buffer.finish(8200));
        buffer.append('B', 8210);
        assertEquals("B", buffer.finish(8220).text);
    }
}
