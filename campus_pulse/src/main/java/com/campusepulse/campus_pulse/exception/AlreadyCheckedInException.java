package com.campusepulse.campus_pulse.exception;

public class AlreadyCheckedInException extends RuntimeException {

    public AlreadyCheckedInException(String message) {
        super(message);
    }
}