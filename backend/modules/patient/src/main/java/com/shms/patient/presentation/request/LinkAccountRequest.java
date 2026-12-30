package com.shms.patient.presentation.request;

import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.Setter;

/**
 * Request payload to link a verified Keycloak user account to an existing patient profile.
 */
@Getter
@Setter
public class LinkAccountRequest {

    @NotBlank
    private String keycloakUserId;
}
