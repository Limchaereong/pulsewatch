package com.pulsewatch.alert.sender.autoaction;

import com.pulsewatch.common.model.Incident;
import com.pulsewatch.common.model.PatternType;
import com.pulsewatch.common.model.Severity;
import com.pulsewatch.alert.sender.AlertChannel;
import com.pulsewatch.alert.sender.AlertSender;
import io.fabric8.kubernetes.api.model.apps.Deployment;
import io.fabric8.kubernetes.client.KubernetesClient;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

/**
 * 자동 액션 실행자
 * 
 * CRITICAL 심각도의 Incident에 대해 자동으로 Kubernetes Scaling 수행
 */
@Slf4j
@Component
@RequiredArgsConstructor
@ConditionalOnProperty(name = "alert.auto-action.enabled", havingValue = "true")
public class AutoActionExecutor implements AlertSender {
    
    private final KubernetesClient kubernetesClient;
    
    @Value("${alert.auto-action.kubernetes.namespace:production}")
    private String namespace;
    
    @Override
    public void send(Incident incident) {
        // CRITICAL 심각도만 자동 액션 수행
        if (incident.getSeverity() != Severity.CRITICAL) {
            log.debug("Auto action skipped for non-critical incident: {}", incident.getIncidentId());
            return;
        }
        
        try {
            AutoAction action = determineAction(incident);
            
            if (action != null) {
                executeAction(action, incident);
            } else {
                log.debug("No auto action determined for incident: {}", incident.getIncidentId());
            }
            
        } catch (Exception e) {
            log.error("Failed to execute auto action: incidentId={}, error={}", 
                incident.getIncidentId(), e.getMessage(), e);
        }
    }
    
    @Override
    public AlertChannel getChannel() {
        return AlertChannel.AUTO_ACTION;
    }
    
    @Override
    public boolean isEnabled() {
        return kubernetesClient != null;
    }
    
    /**
     * Incident 유형에 따른 액션 결정
     */
    private AutoAction determineAction(Incident incident) {
        switch (incident.getPatternType()) {
            case ERROR_SPIKE:
            case LATENCY_DEGRADATION:
            case CASCADING_FAILURE:
                return AutoAction.builder()
                    .type(ActionType.SCALE_UP)
                    .targetService(incident.getServiceId())
                    .scaleMultiplier(2) // 2배로 확장
                    .maxReplicas(10)    // 최대 10개
                    .build();
                    
            case THROUGHPUT_DROP:
                return AutoAction.builder()
                    .type(ActionType.SCALE_UP)
                    .targetService(incident.getServiceId())
                    .scaleMultiplier(1.5) // 1.5배로 확장
                    .maxReplicas(8)       // 최대 8개
                    .build();
                    
            default:
                return null;
        }
    }
    
    /**
     * 액션 실행
     */
    private void executeAction(AutoAction action, Incident incident) {
        switch (action.getType()) {
            case SCALE_UP:
                scaleUp(action, incident);
                break;
            case RESTART:
                restart(action, incident);
                break;
            default:
                log.warn("Unknown action type: {}", action.getType());
        }
    }
    
    /**
     * Scale Up 실행
     */
    private void scaleUp(AutoAction action, Incident incident) {
        try {
            String serviceName = action.getTargetService();
            
            // Deployment 조회
            Deployment deployment = kubernetesClient.apps()
                .deployments()
                .inNamespace(namespace)
                .withName(serviceName)
                .get();
            
            if (deployment == null) {
                log.warn("Deployment not found: namespace={}, name={}", namespace, serviceName);
                return;
            }
            
            int currentReplicas = deployment.getSpec().getReplicas();
            int newReplicas = Math.min(
                (int) (currentReplicas * action.getScaleMultiplier()),
                action.getMaxReplicas()
            );
            
            // 이미 최대치이면 스킵
            if (currentReplicas >= newReplicas) {
                log.info("Service already at or above target replicas: current={}, target={}", 
                    currentReplicas, newReplicas);
                return;
            }
            
            // Scale Up 실행
            kubernetesClient.apps()
                .deployments()
                .inNamespace(namespace)
                .withName(serviceName)
                .scale(newReplicas);
            
            log.info("Auto scaling executed: service={}, replicas={}→{}, incident={}", 
                serviceName, currentReplicas, newReplicas, incident.getIncidentId());
            
            // 액션 기록 저장 (향후 구현)
            recordAction(incident, action, currentReplicas, newReplicas);
            
        } catch (Exception e) {
            log.error("Failed to scale up service: service={}, error={}", 
                action.getTargetService(), e.getMessage(), e);
        }
    }
    
    /**
     * Restart 실행 (향후 구현)
     */
    private void restart(AutoAction action, Incident incident) {
        log.info("Restart action not implemented yet: service={}", action.getTargetService());
    }
    
    /**
     * 액션 기록 저장
     */
    private void recordAction(Incident incident, AutoAction action, int before, int after) {
        // Action history is logged for audit purposes
        log.info("Action recorded: incident={}, action={}, before={}, after={}", 
            incident.getIncidentId(), action.getType(), before, after);
    }
}