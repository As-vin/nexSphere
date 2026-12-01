package com.smart.platform.dispatch.dto;

import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/** Persisted technical profile detected from a project's manifests and source tree. */
@Data
public class ProjectAnalysisDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    private String language;
    private String architecture;
    private List<String> frameworks = new ArrayList<>();
    private List<String> buildTools = new ArrayList<>();
    private List<String> runtimes = new ArrayList<>();
    private List<String> databases = new ArrayList<>();
    private List<String> entrypoints = new ArrayList<>();
    private List<String> modules = new ArrayList<>();
    private List<Dependency> dependencies = new ArrayList<>();
    private String summary;
    private String analysisMethod;
    private String aiProvider;
    private LocalDateTime analyzedAt;

    @Data
    public static class Dependency implements Serializable {
        private static final long serialVersionUID = 1L;

        private String name;
        private String version;
        private String scope;
        private String source;
    }
}
