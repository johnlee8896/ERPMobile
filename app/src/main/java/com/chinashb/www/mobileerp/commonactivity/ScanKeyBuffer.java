package com.chinashb.www.mobileerp.commonactivity;

final class ScanKeyBuffer {
    static final long MAX_GAP_MS = 2000;
    static final int MAX_CHARS = 8192;

    private final StringBuilder chars = new StringBuilder();
    private long firstAt;
    private long lastAt;
    // 相邻字符的最大间隔，区分均匀的逐键延时和传输中途卡顿。
    private long maxGapMs;
    private boolean overflow;

    void append(int codePoint, long now) {
        if (!Character.isValidCodePoint(codePoint) || Character.isISOControl(codePoint)) {
            return;
        }
        // 长时间没有输入视为上一段没有收完，不能拼到下一张标签。
        if (hasPending() && now - lastAt >= MAX_GAP_MS) {
            clear();
        }
        if (!hasPending()) {
            firstAt = now;
        } else {
            maxGapMs = Math.max(maxGapMs, now - lastAt);
        }
        lastAt = now;
        if (chars.length() + Character.charCount(codePoint) > MAX_CHARS) {
            overflow = true;
        }
        if (!overflow) {
            chars.appendCodePoint(codePoint);
        }
    }

    boolean hasPending() {
        return overflow || chars.length() > 0;
    }

    Scan finish(long now) {
        Scan result = null;
        // 由结束键提交；超长或超时不能显示成一条成功的截断码。
        if (hasPending() && !overflow && now - lastAt < MAX_GAP_MS) {
            result = new Scan(chars.toString(), Math.max(0, lastAt - firstAt), maxGapMs,
                    Math.max(0, now - lastAt));
        }
        clear();
        return result;
    }

    void clear() {
        chars.setLength(0);
        firstAt = 0;
        lastAt = 0;
        maxGapMs = 0;
        overflow = false;
    }

    static final class Scan {
        final String text;
        final long durationMs;
        final long maxGapMs;
        final long terminatorGapMs;

        Scan(String text, long durationMs, long maxGapMs, long terminatorGapMs) {
            this.text = text;
            this.durationMs = durationMs;
            this.maxGapMs = maxGapMs;
            this.terminatorGapMs = terminatorGapMs;
        }
    }
}
