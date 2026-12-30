package com.shms.scheduling.presentation.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

import java.util.UUID;

@Getter
@Setter
public class AssignStaffRequest {

    @NotNull
    private UUID staffId;

    @NotBlank
    private String assignedRole;
}
