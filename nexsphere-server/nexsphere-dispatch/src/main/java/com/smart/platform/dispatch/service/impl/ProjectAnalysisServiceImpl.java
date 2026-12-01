package com.smart.platform.dispatch.service.impl;

import com.baomidou.mybatisplus.core.toolkit.StringUtils;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.smart.platform.dispatch.domain.entity.Project;
import com.smart.platform.dispatch.dto.ProjectAnalysisDTO;
import com.smart.platform.dispatch.mapper.ProjectMapper;
import com.smart.platform.dispatch.service.ProjectAnalysisService;
import com.smart.platform.system.domain.entity.strategy.StrategyConfig;
import com.smart.platform.system.exception.BusinessException;
import com.smart.platform.system.service.dict.StrategyConfigService;
import com.smart.platform.system.service.secret.SecretStorageService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.FileVisitResult;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.SimpleFileVisitor;
import java.nio.file.attribute.BasicFileAttributes;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import cn.hutool.http.HttpRequest;
import cn.hutool.http.HttpResponse;
import cn.hutool.json.JSONArray;
import cn.hutool.json.JSONObject;
import cn.hutool.json.JSONUtil;

@Slf4j
@Service
@RequiredArgsConstructor
public class ProjectAnalysisServiceImpl implements ProjectAnalysisService {

    private static final int MAX_FILES = 4000;
    private static final int MAX_MANIFEST_BYTES = 300_000;
    private static final long MAX_LOCKFILE_BYTES = 50_000_000L;
    private static final Set<String> IGNORED_DIRECTORIES = Set.of(
            ".git", ".idea", ".vscode", "node_modules", "vendor", "target", "dist", "build",
            ".gradle", ".next", ".nuxt", "coverage", "out"
    );
    private static final Pattern PACKAGE_LINE = Pattern.compile("(?m)^\\s*([A-Za-z0-9_.@/-]+)\\s*(?:==|~=|>=|<=|>|<|:)\\s*([^;\\s,#]+)");
    private static final Pattern XML_DEPENDENCY = Pattern.compile("(?s)<dependency>\\s*<groupId>(.*?)</groupId>\\s*<artifactId>(.*?)</artifactId>(?:\\s*<version>(.*?)</version>)?");

    private final ProjectMapper projectMapper;
    private final ObjectMapper objectMapper;
    private final StrategyConfigService strategyConfigService;
    private final SecretStorageService secretStorageService;

    @Override
    public ProjectAnalysisDTO analyzeAndSave(Long projectId) {
        Project project = projectMapper.selectById(projectId);
        if (project == null) {
            throw new BusinessException(4001, "项目不存在");
        }
        if (StringUtils.isBlank(project.getLocalPath())) {
            throw new BusinessException(4005, "请先为项目填写本机项目路径");
        }

        Path root = Path.of(project.getLocalPath()).toAbsolutePath().normalize();
        if (!Files.isDirectory(root)) {
            throw new BusinessException(4005, "项目路径不存在或不是文件夹：" + root);
        }

        ProjectAnalysisDTO analysis = inspectProject(root);
        String aiProvider = enrichWithAi(root, analysis);
        analysis.setAiProvider(aiProvider);
        analysis.setAnalysisMethod(aiProvider == null ? "项目文件识别" : "项目文件识别 + AI分析");
        analysis.setAnalyzedAt(LocalDateTime.now());
        try {
            project.setAnalysisJson(objectMapper.writeValueAsString(analysis));
            if (StringUtils.isNotBlank(analysis.getLanguage())) {
                String primaryLanguage = analysis.getLanguage().split(",", 2)[0].trim();
                if (primaryLanguage.length() <= 32) project.setLanguage(primaryLanguage);
            }
            projectMapper.updateById(project);
        } catch (Exception e) {
            throw new BusinessException(4008, "项目分析结果保存失败：" + e.getMessage());
        }
        return analysis;
    }

    private ProjectAnalysisDTO inspectProject(Path root) {
        ProjectAnalysisDTO result = new ProjectAnalysisDTO();
        Set<String> files = collectFiles(root);
        Set<String> languages = new LinkedHashSet<>();
        Set<String> frameworks = new LinkedHashSet<>();
        Set<String> buildTools = new LinkedHashSet<>();
        Set<String> runtimes = new LinkedHashSet<>();
        Set<String> databases = new LinkedHashSet<>();
        Set<String> modules = new LinkedHashSet<>();
        Map<String, String> mavenProperties = collectMavenProperties(root, files);
        Map<String, String> managedVersions = collectManagedVersions(root, files, mavenProperties);

        for (String relative : files) {
            String name = Path.of(relative).getFileName().toString().toLowerCase(Locale.ROOT);
            String content = readManifest(root.resolve(relative));
            if (content == null) continue;
            if (name.equals("yarn.lock")) buildTools.add("Yarn");
            if (name.equals("pnpm-lock.yaml")) buildTools.add("pnpm");
            if (name.equals("package-lock.json")) buildTools.add("npm");

            if (name.equals("package.json")) {
                inspectPackageJson(root, relative, content, languages, frameworks, buildTools, runtimes, databases, result);
            } else if (name.equals("pom.xml")) {
                inspectPom(relative, content, languages, frameworks, buildTools, runtimes, databases,
                        modules, result, mavenProperties, managedVersions);
            } else if (name.equals("requirements.txt") || name.equals("pyproject.toml") || name.equals("pipfile")) {
                inspectPythonManifest(relative, name, content, languages, frameworks, buildTools, runtimes, databases, result);
            } else if (name.equals("go.mod")) {
                languages.add("Go");
                buildTools.add("Go Modules");
                addMatch(runtimes, content, "(?m)^go\\s+([0-9.]+)", "Go ");
                addDependencies(content, relative, result, PACKAGE_LINE);
            } else if (name.equals("cargo.toml")) {
                languages.add("Rust");
                buildTools.add("Cargo");
                addDependencies(content, relative, result, PACKAGE_LINE);
            } else if (name.equals("cmakelists.txt")) {
                languages.add("C++");
                buildTools.add("CMake");
                addMatch(runtimes, content, "(?im)^cmake_minimum_required\\(VERSION\\s+([0-9.]+)", "CMake ");
            } else if (name.endsWith(".csproj") || name.endsWith(".sln")) {
                languages.add("C#");
                if (name.endsWith(".csproj")) {
                    buildTools.add("MSBuild");
                    addMatch(runtimes, content, "<TargetFramework(?:s)?>(.*?)</TargetFramework(?:s)?>", ".NET ");
                    addDependencies(content, relative, result, Pattern.compile("(?s)<PackageReference\\s+Include=\"(.*?)\"\\s+Version=\"(.*?)\""));
                }
            } else if (name.equals("composer.json")) {
                languages.add("PHP");
                buildTools.add("Composer");
                inspectJsonDependencies(content, relative, "require", result);
            } else if (name.equals("gemfile")) {
                languages.add("Ruby");
                buildTools.add("Bundler");
                addDependencies(content, relative, result, Pattern.compile("(?m)^\\s*gem\\s+['\"]([^'\"]+)['\"](?:,\\s*['\"]([^'\"]+)['\"])?"));
            } else if (name.equals("pubspec.yaml")) {
                languages.add("Dart");
                buildTools.add("Pub");
                addMatch(runtimes, content, "(?m)^sdk:\\s*['\"]?([^'\"\\s]+)", "Dart ");
                addYamlDependencies(content, relative, result);
            } else if (name.equals("build.gradle") || name.equals("build.gradle.kts")
                    || name.equals("settings.gradle") || name.equals("settings.gradle.kts")) {
                buildTools.add("Gradle");
                inspectGradle(relative, content, languages, frameworks, runtimes, databases, modules, result);
            } else if (name.equals(".nvmrc") || name.equals(".node-version")) {
                runtimes.add("Node.js " + content.trim());
            }

            if (name.equals(".python-version")) {
                languages.add("Python");
                runtimes.add("Python " + content.trim());
            }
            if (name.equals("dockerfile") || name.startsWith("docker-compose")) {
                buildTools.add("Docker");
            }
        }

        for (String file : files) {
            String lower = file.toLowerCase(Locale.ROOT);
            if (lower.endsWith(".java")) languages.add("Java");
            else if (lower.endsWith(".py")) languages.add("Python");
            else if (lower.endsWith(".go")) languages.add("Go");
            else if (lower.endsWith(".rs")) languages.add("Rust");
            else if (lower.endsWith(".cpp") || lower.endsWith(".cc") || lower.endsWith(".cxx")) languages.add("C++");
            else if (lower.endsWith(".cs")) languages.add("C#");
            else if (lower.endsWith(".php")) languages.add("PHP");
            else if (lower.endsWith(".rb")) languages.add("Ruby");
            else if (lower.endsWith(".dart")) languages.add("Dart");
            else if (lower.endsWith(".vue")) languages.add("Vue / TypeScript");
            else if (lower.endsWith(".ts") || lower.endsWith(".tsx")) languages.add("TypeScript");
            else if (lower.endsWith(".js") || lower.endsWith(".jsx")) languages.add("JavaScript");
            if (lower.endsWith("application.yml") || lower.endsWith("application.yaml") || lower.endsWith("application.properties")) {
                frameworks.add("Spring Boot configuration");
            }
        }

        result.setLanguage(String.join(", ", languages));
        result.setFrameworks(new ArrayList<>(frameworks));
        result.setBuildTools(new ArrayList<>(buildTools));
        result.setRuntimes(new ArrayList<>(runtimes));
        result.setDatabases(new ArrayList<>(databases));
        result.setModules(new ArrayList<>(modules));
        result.setEntrypoints(files.stream().filter(f -> isEntrypoint(Path.of(f).getFileName().toString())).limit(20).toList());
        result.setArchitecture(inferArchitecture(files, frameworks, modules));
        result.setSummary("通过 " + files.size() + " 个项目文件识别到 " + result.getLanguage()
                + "，包含 " + result.getFrameworks().size() + " 个框架/平台和 " + result.getDependencies().size() + " 项依赖。");
        result.setAnalysisMethod("项目文件识别");
        return result;
    }

    private Set<String> collectFiles(Path root) {
        Set<String> files = new LinkedHashSet<>();
        try {
            Files.walkFileTree(root, new SimpleFileVisitor<>() {
                @Override
                public FileVisitResult preVisitDirectory(Path dir, BasicFileAttributes attrs) {
                    if (!dir.equals(root) && IGNORED_DIRECTORIES.contains(dir.getFileName().toString().toLowerCase(Locale.ROOT))) {
                        return FileVisitResult.SKIP_SUBTREE;
                    }
                    return root.relativize(dir).getNameCount() > 5 ? FileVisitResult.SKIP_SUBTREE : FileVisitResult.CONTINUE;
                }

                @Override
                public FileVisitResult visitFile(Path file, BasicFileAttributes attrs) {
                    if (files.size() >= MAX_FILES) return FileVisitResult.TERMINATE;
                    if (attrs.isRegularFile() && isRelevantFile(file.getFileName().toString())) {
                        files.add(root.relativize(file).toString());
                    }
                    return FileVisitResult.CONTINUE;
                }
            });
        } catch (IOException e) {
            log.warn("项目文件清单读取不完整，path={}, error={}", root, e.getMessage());
        }
        return files;
    }

    private boolean isRelevantFile(String fileName) {
        String name = fileName.toLowerCase(Locale.ROOT);
        return name.equals("package.json") || name.equals("package-lock.json") || name.equals("pnpm-lock.yaml")
                || name.equals("yarn.lock") || name.equals("pom.xml") || name.equals("requirements.txt")
                || name.equals("pyproject.toml") || name.equals("pipfile") || name.equals("go.mod")
                || name.equals("cargo.toml") || name.equals("cmakelists.txt") || name.endsWith(".csproj")
                || name.endsWith(".sln") || name.equals("composer.json") || name.equals("gemfile")
                || name.equals("pubspec.yaml") || name.equals(".python-version") || name.equals("dockerfile")
                || name.startsWith("docker-compose") || name.equals("settings.gradle")
                || name.equals("settings.gradle.kts") || name.equals("build.gradle") || name.equals("build.gradle.kts")
                || name.equals("application.yml") || name.equals("application.yaml") || name.equals("application.properties")
                || name.equals(".nvmrc") || name.equals(".node-version");
    }

    private String readManifest(Path path) {
        try {
            if (Files.size(path) > MAX_MANIFEST_BYTES) return null;
            return Files.readString(path, StandardCharsets.UTF_8);
        } catch (IOException e) {
            return null;
        }
    }

    private void inspectPackageJson(Path root, String relative, String content, Set<String> languages,
                                    Set<String> frameworks, Set<String> buildTools, Set<String> runtimes,
                                    Set<String> databases, ProjectAnalysisDTO result) {
        languages.add("JavaScript / TypeScript");
        buildTools.add("npm-compatible package manager");
        try {
            JsonNode json = objectMapper.readTree(content);
            if (json.has("engines") && json.path("engines").has("node")) runtimes.add("Node.js " + json.path("engines").path("node").asText());
            Path parent = root.resolve(relative).getParent();
            Map<String, String> lockedVersions = readNpmLockVersions(parent.resolve("package-lock.json"));
            for (String depKey : List.of("dependencies", "devDependencies", "peerDependencies")) {
                JsonNode deps = json.path(depKey);
                if (!deps.isObject()) continue;
                deps.fields().forEachRemaining(entry -> {
                    String name = entry.getKey();
                    String declared = entry.getValue().asText();
                    String version = lockedVersions.getOrDefault(name, declared);
                    addDependency(result, name, version, depKey, relative);
                    detectNpmPackage(name, declared, frameworks, databases);
                });
            }
            if (json.has("workspaces")) buildTools.add("npm workspaces");
            String packageManager = json.path("packageManager").asText("");
            if (!packageManager.isBlank()) buildTools.add(packageManager);
        } catch (Exception e) {
            log.debug("package.json解析失败，file={}", relative, e);
        }
    }

    private Map<String, String> readNpmLockVersions(Path lockPath) {
        Map<String, String> versions = new HashMap<>();
        try {
            if (!Files.isRegularFile(lockPath) || Files.size(lockPath) > MAX_LOCKFILE_BYTES) return versions;
            JsonNode lock = objectMapper.readTree(Files.readString(lockPath, StandardCharsets.UTF_8));
            JsonNode packages = lock.path("packages");
            if (packages.isObject()) {
                packages.fields().forEachRemaining(entry -> {
                    String key = entry.getKey();
                    if (!key.startsWith("node_modules/")) return;
                    String name = key.substring("node_modules/".length());
                    int firstSlash = name.indexOf('/');
                    if (name.startsWith("@")) {
                        if (firstSlash < 0 || name.indexOf('/', firstSlash + 1) >= 0) return;
                    } else if (firstSlash >= 0) {
                        return;
                    }
                    String version = entry.getValue().path("version").asText("");
                    if (!version.isBlank()) versions.putIfAbsent(name, version);
                });
            }
        } catch (Exception e) {
            log.debug("package-lock.json解析失败，file={}", lockPath, e);
        }
        return versions;
    }

    private void inspectGradle(String relative, String content, Set<String> languages, Set<String> frameworks,
                               Set<String> runtimes, Set<String> databases, Set<String> modules,
                               ProjectAnalysisDTO result) {
        String lower = content.toLowerCase(Locale.ROOT);
        if (lower.contains("org.springframework.boot")) frameworks.add("Spring Boot");
        if (lower.contains("com.android.application") || lower.contains("com.android.library")) frameworks.add("Android Gradle Plugin");
        if (lower.contains("org.jetbrains.kotlin")) languages.add("Kotlin");
        if (lower.contains("java")) languages.add("Java");
        addMatch(runtimes, content, "(?m)(?:sourceCompatibility|jvmTarget)\\s*(?:=|\\s)\\s*['\"]?([0-9.]+)", "JVM ");
        Matcher dependencies = Pattern.compile("(?m)(?:implementation|api|runtimeOnly|compileOnly|testImplementation)\\s*\\(?['\"]([^:'\"]+):([^:'\"]+):([^'\"]+)['\"]\\)?").matcher(content);
        while (dependencies.find() && result.getDependencies().size() < 250) {
            String group = dependencies.group(1);
            String artifact = dependencies.group(2);
            addDependency(result, group + ":" + artifact, dependencies.group(3), "Gradle", relative);
            detectJavaDependency(artifact, group, frameworks, databases);
        }
        Matcher included = Pattern.compile("(?m)^\\s*include\\s*\\(?['\"]:([^'\"]+)['\"]\\)?").matcher(content);
        while (included.find()) modules.add(included.group(1).replace(':', '/'));
    }

    private void inspectPom(String relative, String content, Set<String> languages, Set<String> frameworks,
                            Set<String> buildTools, Set<String> runtimes, Set<String> databases,
                            Set<String> modules, ProjectAnalysisDTO result, Map<String, String> properties,
                            Map<String, String> managedVersions) {
        languages.add("Java");
        buildTools.add("Maven");
        addMatch(runtimes, content, "(?s)<(?:java.version|maven.compiler.release|maven.compiler.source)>(.*?)</(?:java.version|maven.compiler.release|maven.compiler.source)>", "Java ");
        String springBootVersion = properties.get("spring-boot.version");
        if (content.contains("spring-boot") && springBootVersion != null) frameworks.add("Spring Boot " + springBootVersion);
        String springCloudVersion = properties.get("spring-cloud.version");
        if (content.contains("spring-cloud") && springCloudVersion != null) frameworks.add("Spring Cloud " + springCloudVersion);
        Matcher deps = XML_DEPENDENCY.matcher(content);
        while (deps.find()) {
            String group = deps.group(1).trim();
            String artifact = deps.group(2).trim();
            String version = deps.group(3) == null
                    ? managedVersions.getOrDefault(group + ":" + artifact, "由父级或 BOM 管理")
                    : resolveMavenProperty(deps.group(3).trim(), properties);
            addDependency(result, group + ":" + artifact, version, "compile", relative);
            detectJavaDependency(artifact, group, frameworks, databases);
        }
        Matcher moduleMatcher = Pattern.compile("(?s)<module>\\s*(.*?)\\s*</module>").matcher(content);
        while (moduleMatcher.find()) modules.add(moduleMatcher.group(1).trim());
        if (!modules.isEmpty()) buildTools.add("Maven 多模块");
    }

    private Map<String, String> collectMavenProperties(Path root, Set<String> files) {
        Map<String, String> properties = new HashMap<>();
        Pattern propertyPattern = Pattern.compile("(?s)<properties>(.*?)</properties>");
        Pattern entryPattern = Pattern.compile("<([A-Za-z0-9_.-]+)>\\s*([^<>]+?)\\s*</\\1>");
        for (String file : files) {
            if (!Path.of(file).getFileName().toString().equalsIgnoreCase("pom.xml")) continue;
            String content = readManifest(root.resolve(file));
            if (content == null) continue;
            Matcher block = propertyPattern.matcher(content);
            if (!block.find()) continue;
            Matcher entry = entryPattern.matcher(block.group(1));
            while (entry.find()) properties.putIfAbsent(entry.group(1), entry.group(2).trim());
        }
        properties.replaceAll((key, value) -> resolveMavenProperty(value, properties));
        return properties;
    }

    private Map<String, String> collectManagedVersions(Path root, Set<String> files, Map<String, String> properties) {
        Map<String, String> versions = new HashMap<>();
        Pattern dependencyManagement = Pattern.compile("(?s)<dependencyManagement>\\s*<dependencies>(.*?)</dependencies>\\s*</dependencyManagement>");
        Matcher dependencies;
        for (String file : files) {
            if (!Path.of(file).getFileName().toString().equalsIgnoreCase("pom.xml")) continue;
            String content = readManifest(root.resolve(file));
            if (content == null) continue;
            Matcher block = dependencyManagement.matcher(content);
            if (!block.find()) continue;
            dependencies = XML_DEPENDENCY.matcher(block.group(1));
            while (dependencies.find()) {
                String group = dependencies.group(1).trim();
                String artifact = dependencies.group(2).trim();
                String version = dependencies.group(3);
                if (version != null) versions.putIfAbsent(group + ":" + artifact, resolveMavenProperty(version.trim(), properties));
            }
        }
        return versions;
    }

    private String resolveMavenProperty(String value, Map<String, String> properties) {
        Matcher property = Pattern.compile("\\$\\{([^}]+)}").matcher(value);
        StringBuffer resolved = new StringBuffer();
        while (property.find()) {
            String replacement = properties.getOrDefault(property.group(1), property.group());
            property.appendReplacement(resolved, Matcher.quoteReplacement(replacement));
        }
        property.appendTail(resolved);
        return resolved.toString();
    }

    private void inspectPythonManifest(String relative, String name, String content, Set<String> languages,
                                      Set<String> frameworks, Set<String> buildTools, Set<String> runtimes,
                                      Set<String> databases, ProjectAnalysisDTO result) {
        languages.add("Python");
        buildTools.add(name.equals("requirements.txt") ? "pip" : name.equals("pipfile") ? "Pipenv" : "pyproject.toml");
        addMatch(runtimes, content, "(?m)^requires-python\\s*=\\s*['\"]([^'\"]+)", "Python ");
        addMatch(runtimes, content, "(?m)^python_version\\s*=\\s*['\"]([^'\"]+)", "Python ");
        addDependencies(content, relative, result, PACKAGE_LINE);
        String lower = content.toLowerCase(Locale.ROOT);
        if (lower.contains("django")) frameworks.add("Django");
        if (lower.contains("flask")) frameworks.add("Flask");
        if (lower.contains("fastapi")) frameworks.add("FastAPI");
        if (lower.contains("sqlalchemy")) frameworks.add("SQLAlchemy");
        detectDatabases(lower, databases);
    }

    private void inspectJsonDependencies(String content, String relative, String section, ProjectAnalysisDTO result) {
        try {
            JsonNode deps = objectMapper.readTree(content).path(section);
            if (deps.isObject()) deps.fields().forEachRemaining(e -> addDependency(result, e.getKey(), e.getValue().asText(), section, relative));
        } catch (Exception ignored) {
            // Invalid manifests are reported through the AI summary and can still yield file-based language detection.
        }
    }

    private void addYamlDependencies(String content, String relative, ProjectAnalysisDTO result) {
        addDependencies(content, relative, result, Pattern.compile("(?m)^  ([A-Za-z0-9_]+):\\s*([^\\s#]+)?"));
    }

    private void addDependencies(String content, String relative, ProjectAnalysisDTO result, Pattern pattern) {
        Matcher matcher = pattern.matcher(content);
        while (matcher.find() && result.getDependencies().size() < 250) {
            addDependency(result, matcher.group(1), matcher.groupCount() > 1 ? matcher.group(2) : "未声明", "runtime", relative);
        }
    }

    private void addDependency(ProjectAnalysisDTO result, String name, String version, String scope, String source) {
        if (result.getDependencies().size() >= 250) return;
        ProjectAnalysisDTO.Dependency dependency = new ProjectAnalysisDTO.Dependency();
        dependency.setName(name);
        dependency.setVersion(version == null || version.isBlank() ? "未声明" : version);
        dependency.setScope(scope);
        dependency.setSource(source);
        result.getDependencies().add(dependency);
    }

    private void detectNpmPackage(String name, String version, Set<String> frameworks, Set<String> databases) {
        String lower = name.toLowerCase(Locale.ROOT);
        if (lower.equals("vue")) frameworks.add("Vue " + version);
        else if (lower.equals("react")) frameworks.add("React " + version);
        else if (lower.equals("next")) frameworks.add("Next.js " + version);
        else if (lower.equals("nuxt")) frameworks.add("Nuxt " + version);
        else if (lower.equals("vite")) frameworks.add("Vite " + version);
        else if (lower.equals("express")) frameworks.add("Express " + version);
        else if (lower.equals("@nestjs/core")) frameworks.add("NestJS " + version);
        else if (lower.equals("@angular/core")) frameworks.add("Angular " + version);
        detectDatabases(lower, databases);
    }

    private void detectJavaDependency(String artifact, String group, Set<String> frameworks, Set<String> databases) {
        String lower = (group + ":" + artifact).toLowerCase(Locale.ROOT);
        if (artifact.contains("spring-boot-starter")) frameworks.add("Spring Boot");
        if (lower.contains("mybatis-plus")) frameworks.add("MyBatis Plus");
        if (lower.contains("hibernate") || lower.contains("spring-boot-starter-data-jpa")) frameworks.add("Spring Data JPA / Hibernate");
        detectDatabases(lower, databases);
    }

    private void detectDatabases(String value, Set<String> databases) {
        if (value.contains("mysql")) databases.add("MySQL");
        if (value.contains("postgres") || value.contains("pgsql")) databases.add("PostgreSQL");
        if (value.contains("mongodb") || value.contains("mongo")) databases.add("MongoDB");
        if (value.contains("redis")) databases.add("Redis");
        if (value.contains("sqlite")) databases.add("SQLite");
        if (value.contains("mariadb")) databases.add("MariaDB");
    }

    private void addMatch(Set<String> target, String content, String regex, String prefix) {
        Matcher matcher = Pattern.compile(regex).matcher(content);
        if (matcher.find()) target.add(prefix + matcher.group(1).trim());
    }

    private void addMatch(List<String> target, String content, String regex, String prefix) {
        Matcher matcher = Pattern.compile(regex).matcher(content);
        if (matcher.find()) target.add(prefix + matcher.group(1).trim());
    }

    private String inferArchitecture(Set<String> files, Set<String> frameworks, Set<String> modules) {
        boolean frontend = frameworks.stream().anyMatch(f -> f.startsWith("Vue") || f.startsWith("React") || f.startsWith("Angular") || f.startsWith("Next") || f.startsWith("Nuxt"));
        boolean backend = frameworks.stream().anyMatch(f -> f.contains("Spring") || f.contains("Django") || f.contains("Flask") || f.contains("FastAPI") || f.contains("Express") || f.contains("NestJS"));
        if (modules.size() > 1) return "多模块工程（" + modules.size() + " 个声明模块）";
        if (frontend && backend) return "前后端同仓库工程";
        if (frontend) return "前端单页应用";
        if (backend) return "后端服务应用";
        if (files.stream().anyMatch(f -> f.endsWith(".html"))) return "静态网站或传统 Web 项目";
        return "单体工程，具体分层需结合源码确认";
    }

    private boolean isEntrypoint(String fileName) {
        String name = fileName.toLowerCase(Locale.ROOT);
        return name.equals("main.java") || name.equals("application.java") || name.equals("main.py")
                || name.equals("app.py") || name.equals("main.go") || name.equals("main.rs")
                || name.equals("main.ts") || name.equals("main.js") || name.equals("index.html")
                || name.equals("manage.py") || name.equals("dockerfile");
    }

    private String enrichWithAi(Path root, ProjectAnalysisDTO analysis) {
        try {
            StrategyConfig config = strategyConfigService.getByKey("ai_vendor_strategy");
            if (config == null || StringUtils.isBlank(config.getConfigValue())) return null;
            JsonNode rootConfig = objectMapper.readTree(config.getConfigValue());
            if (!rootConfig.path("enabled").asBoolean(false)) return null;
            JsonNode vendors = rootConfig.path("vendors");
            if (!vendors.isArray()) return null;
            JsonNode vendor = null;
            for (JsonNode candidate : vendors) {
                if (candidate.path("enabled").asBoolean(false) && "success".equals(candidate.path("testStatus").asText())) {
                    vendor = candidate;
                    break;
                }
            }
            if (vendor == null) return null;

            String vendorId = vendor.path("id").asText();
            String apiUrl = vendor.path("apiUrl").asText();
            String model = vendor.path("model").asText();
            String apiKey = secretStorageService.getSecretByRefAndType("ai_vendor", vendorId, "apiKey");
            if (StringUtils.isBlank(vendorId) || StringUtils.isBlank(apiUrl) || StringUtils.isBlank(model) || StringUtils.isBlank(apiKey)) return null;

            String manifestContext = collectFiles(root).stream()
                    .limit(24)
                    .map(file -> {
                        String content = readManifest(root.resolve(file));
                        return content == null ? "" : "### " + file + "\n" + redactSecrets(content);
                    })
                    .reduce("", (left, right) -> left + "\n" + right);
            String prompt = "你是软件项目技术栈分析器。只依据给出的文件清单和配置内容，返回 JSON 对象，字段为 architecture、summary、frameworks、databases、modules、entrypoints。" +
                    "frameworks/databases/modules/entrypoints 都是字符串数组。未知内容写入 summary 的不确定性说明，不要猜测版本，不要输出 Markdown。" +
                    "\n已静态识别信息：" + objectMapper.writeValueAsString(analysis) +
                    "\n项目文件内容：\n" + manifestContext.substring(0, Math.min(manifestContext.length(), 24000));

            JSONObject requestBody = new JSONObject();
            requestBody.set("model", model);
            requestBody.set("temperature", 0.1);
            requestBody.set("max_tokens", 1400);
            JSONArray messages = new JSONArray();
            messages.add(new JSONObject().set("role", "user").set("content", prompt));
            requestBody.set("messages", messages);
            try (HttpResponse response = HttpRequest.post(apiUrl)
                    .header("Authorization", "Bearer " + apiKey)
                    .header("Content-Type", "application/json")
                    .body(requestBody.toString())
                    .timeout(45000)
                    .execute()) {
                if (response.getStatus() != 200) {
                    log.warn("项目 AI 分析调用失败，HTTP {}", response.getStatus());
                    return null;
                }
                JSONObject responseJson = JSONUtil.parseObj(response.body());
                JSONArray choices = responseJson.getJSONArray("choices");
                if (choices == null || choices.isEmpty()) return null;
                String content = choices.getJSONObject(0).getJSONObject("message").getStr("content", "").trim();
                JsonNode ai = objectMapper.readTree(stripCodeFence(content));
                mergeAi(analysis, ai);
                return vendor.path("name").asText(model);
            }
        } catch (Exception e) {
            log.warn("项目 AI 分析未完成，保留本地文件识别结果：{}", e.getMessage());
            return null;
        }
    }

    private String stripCodeFence(String content) {
        return content.replaceFirst("(?s)^```(?:json)?\\s*", "").replaceFirst("\\s*```$", "").trim();
    }

    private String redactSecrets(String content) {
        return content.replaceAll(
                "(?im)^(\\s*[^#\\r\\n]*(?:password|secret|token|api[_-]?key|access[_-]?key)[^:=\\r\\n]*[:=]\\s*).+$",
                "$1<redacted>"
        );
    }

    private void mergeAi(ProjectAnalysisDTO analysis, JsonNode ai) {
        if (StringUtils.isNotBlank(ai.path("architecture").asText())) analysis.setArchitecture(ai.path("architecture").asText());
        if (StringUtils.isNotBlank(ai.path("summary").asText())) analysis.setSummary(ai.path("summary").asText());
        mergeStringArray(analysis.getFrameworks(), ai.path("frameworks"));
        mergeStringArray(analysis.getDatabases(), ai.path("databases"));
        mergeStringArray(analysis.getModules(), ai.path("modules"));
        mergeStringArray(analysis.getEntrypoints(), ai.path("entrypoints"));
    }

    private void mergeStringArray(List<String> target, JsonNode values) {
        if (values instanceof ArrayNode) {
            for (JsonNode value : values) {
                String item = value.asText().trim();
                if (!item.isEmpty() && !target.contains(item)) target.add(item);
            }
        }
    }
}
