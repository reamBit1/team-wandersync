package com.wandersync.service;

/** Thrown when an invite link is unknown or has been turned off (FR-17). */
public class InvalidInviteException extends RuntimeException {
    public InvalidInviteException() {
        super("This invite link is not valid.");
    }
}