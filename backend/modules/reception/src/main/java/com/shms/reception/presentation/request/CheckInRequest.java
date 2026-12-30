package com.shms.reception.presentation.request;

import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

import java.util.UUID;

@Getter
@Setter
public class CheckInRequest {

    private UUID appointmentId;

    @NotNull
    private UUID patientId;

    @NotNull
    private UUID departmentId;

    @NotNull
    private UUID roomId;

    private String source;
    private UUID receptionistId;
    private String ticketPrefix;
}
