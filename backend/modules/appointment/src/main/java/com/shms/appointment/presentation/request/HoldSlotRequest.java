package com.shms.appointment.presentation.request;

import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

import java.util.UUID;

@Getter
@Setter
public class HoldSlotRequest {

    @NotNull
    private UUID slotId;

    @NotNull
    private UUID patientId;
}
