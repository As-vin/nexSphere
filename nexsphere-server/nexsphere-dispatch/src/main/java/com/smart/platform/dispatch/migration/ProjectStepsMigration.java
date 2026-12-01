///**
// * @module 调度中心模块
// * @fileName ProjectStepsMigration
// * @desc 项目启动步骤字段拆分迁移：将 steps_json 拆分为 startup_steps_json 和 stop_steps_json
// * @author Smart Platform Team
// * @createTime 2026-06-24
// */
//package com.smart.platform.dispatch.migration;
//
//import com.fasterxml.jackson.core.type.TypeReference;
//import com.fasterxml.jackson.databind.ObjectMapper;
//import com.smart.platform.dispatch.mapper.ProjectMapper;
//import lombok.RequiredArgsConstructor;
//import lombok.extern.slf4j.Slf4j;
//import org.springframework.boot.context.event.ApplicationReadyEvent;
//import org.springframework.context.event.EventListener;
//import org.springframework.stereotype.Component;
//
//import java.util.List;
//import java.util.Map;
//
///**
// * 项目步骤配置字段拆分迁移器
// * <p>
// * 将 sp_project 表中混合存储的 steps_json 拆分为独立的 startup_steps_json 和 stop_steps_json。
// * 仅处理 steps_json 有值且两个新字段均为空的记录，确保幂等性（可重复执行）。
// * </p>
// */
//@Slf4j
//@Component
//@RequiredArgsConstructor
//public class ProjectStepsMigration {
//
//    private final ProjectMapper projectMapper;
//    private final ObjectMapper objectMapper = new ObjectMapper();
//
//    @EventListener(ApplicationReadyEvent.class)
//    public void migrate() {
//        try {
//            List<Map<String, Object>> rows = projectMapper.selectNeedMigrate();
//
//            if (rows.isEmpty()) {
//                log.info("项目步骤字段拆分迁移：无需要迁移的记录");
//                return;
//            }
//
//            log.info("项目步骤字段拆分迁移：发现 {} 条需要迁移的记录", rows.size());
//
//            for (Map<String, Object> row : rows) {
//                Long id = ((Number) row.get("id")).longValue();
//                String stepsJson = (String) row.get("steps_json");
//                try {
//                    List<Map<String, Object>> steps = objectMapper.readValue(stepsJson, new TypeReference<>() {});
//
//                    List<Map<String, Object>> startupSteps = steps.stream()
//                            .filter(s -> !"stop".equals(s.get("kind")))
//                            .peek(s -> s.remove("kind"))
//                            .toList();
//
//                    List<Map<String, Object>> stopSteps = steps.stream()
//                            .filter(s -> "stop".equals(s.get("kind")))
//                            .peek(s -> s.remove("kind"))
//                            .toList();
//
//                    String startupStepsJson = objectMapper.writeValueAsString(startupSteps);
//                    String stopStepsJson = objectMapper.writeValueAsString(stopSteps);
//
//                    projectMapper.updateStepsJson(id, startupStepsJson, stopStepsJson);
//                    log.info("项目步骤字段拆分迁移成功：projectId={}", id);
//                } catch (Exception e) {
//                    log.error("项目步骤字段拆分迁移失败：projectId={}, stepsJson={}", id, stepsJson, e);
//                }
//            }
//
//            log.info("项目步骤字段拆分迁移完成");
//        } catch (Exception e) {
//            log.error("项目步骤字段拆分迁移异常", e);
//        }
//    }
//}
