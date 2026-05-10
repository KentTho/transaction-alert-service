package com.bbo.transactionalert.exception;

public class AlertAlreadyAcknowledgedException extends RuntimeException {

    public AlertAlreadyAcknowledgedException(Long alertId) {
        super("Alert already acknowledged with id: " + alertId);
    }
}
