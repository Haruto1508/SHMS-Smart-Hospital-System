package com.shms.appointment.domain.exception;

import com.shms.common.exception.ErrorCode;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;

@Getter
@RequiredArgsConstructor
public enum AppointmentErrorCode implements ErrorCode {

    SLOT_NOT_FOUND("APPOINTMENT_SLOT_UNAVAILABLE", AppointmentErrorMessageCode.SLOT_NOT_FOUND, HttpStatus.NOT_FOUND),
    SLOT_FULL("APPOINTMENT_SLOT_FULL", AppointmentErrorMessageCode.SLOT_FULL, HttpStatus.CONFLICT),
    SLOT_IN_PAST("APPOINTMENT_DATE_IN_PAST", AppointmentErrorMessageCode.SLOT_IN_PAST, HttpStatus.BAD_REQUEST),
    HOLD_NOT_FOUND("APPOINTMENT_HOLD_NOT_FOUND", AppointmentErrorMessageCode.HOLD_NOT_FOUND, HttpStatus.NOT_FOUND),
    HOLD_EXPIRED("APPOINTMENT_HOLD_EXPIRED", AppointmentErrorMessageCode.HOLD_EXPIRED, HttpStatus.CONFLICT),
    APPOINTMENT_NOT_FOUND("APPOINTMENT_NOT_FOUND", AppointmentErrorMessageCode.NOT_FOUND, HttpStatus.NOT_FOUND),
    INVALID_STATE("APPOINTMENT_INVALID_STATE", AppointmentErrorMessageCode.INVALID_STATE, HttpStatus.CONFLICT);

    private final String code;
    private final String messageKey;
    private final HttpStatus httpStatus;
}
