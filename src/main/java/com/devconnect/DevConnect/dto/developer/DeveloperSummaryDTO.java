package com.devconnect.DevConnect.dto.developer;

/**
 * Small, bounded representation of a developer used inside project responses.
 * Only the information a project needs is included, avoiding deep object graphs.
 */
public class DeveloperSummaryDTO {

    private Long developerId;
    private String name;

    public DeveloperSummaryDTO() {
    }

    public DeveloperSummaryDTO(Long developerId, String name) {
        this.developerId = developerId;
        this.name = name;
    }

    public Long getDeveloperId() {
        return developerId;
    }

    public void setDeveloperId(Long developerId) {
        this.developerId = developerId;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }
}
