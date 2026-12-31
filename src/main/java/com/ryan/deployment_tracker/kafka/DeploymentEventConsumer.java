package com.ryan.deployment_tracker.kafka;

import com.ryan.deployment_tracker.event.DeploymentCreatedEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
public class DeploymentEventConsumer {

    private static final Logger logger = LoggerFactory.getLogger(DeploymentEventConsumer.class);

    @KafkaListener(topics = "deployment-events", groupId = "deployment-tracker-group")
    public void consumeDeploymentCreatedEvent(DeploymentCreatedEvent event){

        logger.info("Received deployment event {}", event);
    }
}