package com.base.cms.common.constant;

public final class ValidationConstants {

    private ValidationConstants() {}

    // ── Phone ──────────────────────────────────────────────
    /** Số điện thoại Việt Nam: bắt đầu bằng 0 hoặc +84, theo sau là 9 chữ số. */
    public static final String PHONE_PATTERN = "^(0|\\+84)\\d{9}$";

    // ── Username ───────────────────────────────────────────
    public static final int USERNAME_MIN_LENGTH = 3;
    public static final int USERNAME_MAX_LENGTH = 50;

    // ── Password ───────────────────────────────────────────
    public static final int PASSWORD_MIN_LENGTH = 8;
    public static final int PASSWORD_MAX_LENGTH = 100;

    // ── Name ───────────────────────────────────────────────
    public static final int NAME_MAX_LENGTH = 100;

    // ── Email ──────────────────────────────────────────────
    public static final int EMAIL_MAX_LENGTH = 100;
}
