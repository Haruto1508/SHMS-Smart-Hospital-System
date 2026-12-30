package com.shms.appointment.presentation.request;

import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

import java.util.UUID;

@Getter
@Setter
public class ConfirmAppointmentRequest {

    @NotNull
    private UUID holdId;

    private String reasonForVisit;
}
