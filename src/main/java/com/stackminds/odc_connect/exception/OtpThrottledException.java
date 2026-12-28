package com.stackminds.odc_connect.exception;

public class OtpThrottledException extends RuntimeException {
	public OtpThrottledException(String message) {
		super(message);
	}
}
