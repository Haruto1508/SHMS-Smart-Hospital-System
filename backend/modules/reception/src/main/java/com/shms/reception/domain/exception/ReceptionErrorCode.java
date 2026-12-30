package com.shms.reception.domain.exception;

import com.shms.common.exception.ErrorCode;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;

@Getter
@RequiredArgsConstructor
public enum ReceptionErrorCode implements ErrorCode {

    DUPLICATE_CHECKIN("PATIENT_VISIT_ALREADY_CREATED", ReceptionErrorMessageCode.DUPLICATE_CHECKIN, HttpStatus.CONFLICT),
    TICKET_NOT_FOUND("QUEUE_TICKET_NOT_FOUND", ReceptionErrorMessageCode.TICKET_NOT_FOUND, HttpStatus.NOT_FOUND),
    INVALID_TICKET_STATE("QUEUE_TICKET_INVALID_STATE", ReceptionErrorMessageCode.INVALID_STATE, HttpStatus.CONFLICT),
    RECALL_LIMIT_EXCEEDED("QUEUE_RECALL_LIMIT_EXCEEDED", ReceptionErrorMessageCode.RECALL_LIMIT, HttpStatus.CONFLICT);

    private final String code;
    private final String messageKey;
    private final HttpStatus httpStatus;
}
