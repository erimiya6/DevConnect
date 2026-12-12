package com.devconnect.DevConnect.dto.developer;

/**
 * Request body for PUT /api/v1/developers/{id}.
 *
 * PUT is a full replacement, so it has exactly the same required fields as
 * create. Optional fields that are omitted become null (cleared), except for
 * skills: a missing/null skillIds list clears the developer's skills.
 *
 * developerId, createdAt and updatedAt stay server-controlled.
 */
public class UpdateDeveloperRequestDTO extends CreateDeveloperRequestDTO {

    public UpdateDeveloperRequestDTO() {
        super();
    }
}
