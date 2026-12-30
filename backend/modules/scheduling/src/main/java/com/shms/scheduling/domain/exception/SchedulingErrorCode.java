package com.shms.scheduling.domain.exception;

import com.shms.common.exception.ErrorCode;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;

@Getter
@RequiredArgsConstructor
public enum SchedulingErrorCode implements ErrorCode {

    SHIFT_NOT_FOUND("SCHEDULING_SHIFT_NOT_FOUND", SchedulingErrorMessageCode.NOT_FOUND, HttpStatus.NOT_FOUND),
    INVALID_SHIFT_TIME("SCHEDULING_INVALID_TIME", SchedulingErrorMessageCode.INVALID_TIME, HttpStatus.BAD_REQUEST),
    ROOM_CONFLICT("SCHEDULING_ROOM_CONFLICT", SchedulingErrorMessageCode.ROOM_CONFLICT, HttpStatus.CONFLICT),
    INVALID_STATE("SCHEDULING_INVALID_STATE", SchedulingErrorMessageCode.INVALID_STATE, HttpStatus.CONFLICT),
    STAFF_ALREADY_ASSIGNED("SCHEDULING_STAFF_ALREADY_ASSIGNED", SchedulingErrorMessageCode.STAFF_ALREADY_ASSIGNED, HttpStatus.CONFLICT);

    private final String code;
    private final String messageKey;
    private final HttpStatus httpStatus;
}
