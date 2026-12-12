package com.devconnect.DevConnect.dto.project;

import com.devconnect.DevConnect.dto.developer.DeveloperSummaryDTO;
import com.devconnect.DevConnect.model.MemberRole;

import java.time.LocalDateTime;

/**
 * Bounded representation of a project membership row.
 * The project itself is not repeated here (the client already has it).
 */
public class ProjectMemberResponseDTO {

    private Long projectMemberId;
    private DeveloperSummaryDTO developer;
    private MemberRole memberRole;
    private LocalDateTime joinedAt;

    public ProjectMemberResponseDTO() {
    }

    public Long getProjectMemberId() {
        return projectMemberId;
    }

    public void setProjectMemberId(Long projectMemberId) {
        this.projectMemberId = projectMemberId;
    }

    public DeveloperSummaryDTO getDeveloper() {
        return developer;
    }

    public void setDeveloper(DeveloperSummaryDTO developer) {
        this.developer = developer;
    }

    public MemberRole getMemberRole() {
        return memberRole;
    }

    public void setMemberRole(MemberRole memberRole) {
        this.memberRole = memberRole;
    }

    public LocalDateTime getJoinedAt() {
        return joinedAt;
    }

    public void setJoinedAt(LocalDateTime joinedAt) {
        this.joinedAt = joinedAt;
    }
}
