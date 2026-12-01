package com.smart.platform.dispatch.service;

import com.smart.platform.dispatch.dto.ProjectAnalysisDTO;

public interface ProjectAnalysisService {

    ProjectAnalysisDTO analyzeAndSave(Long projectId);
}
