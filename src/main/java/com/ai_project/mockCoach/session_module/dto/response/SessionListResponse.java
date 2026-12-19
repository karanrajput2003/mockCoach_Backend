
package com.ai_project.mockCoach.session_module.dto.response;

import lombok.Builder;
import lombok.Getter;

import java.util.List;

@Getter
@Builder
public class SessionListResponse {

    private List<SessionResponse> sessions;

    private int currentPage;

    private int totalPages;

    private long totalElements;

    private int pageSize;
}
