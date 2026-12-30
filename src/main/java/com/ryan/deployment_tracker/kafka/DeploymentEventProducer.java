package com.ryan.deployment_tracker.kafka;

import com.ryan.deployment_tracker.event.DeploymentCreatedEvent;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

@Component
public class DeploymentEventProducer {

    private static final String TOPIC = "deployment-events";

    private final KafkaTemplate<String, DeploymentCreatedEvent> kafkaTemplate;

    public DeploymentEventProducer(KafkaTemplate<String, DeploymentCreatedEvent> kafkaTemplate){
        this.kafkaTemplate = kafkaTemplate;
    }

    public void sendDeploymentCreatedEvent(DeploymentCreatedEvent event){
        kafkaTemplate.send(TOPIC, event.deploymentId().toString(), event);
    }
}