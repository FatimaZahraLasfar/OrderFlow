package org.fzl.inventoryservice.config;

import org.axonframework.config.EventProcessingConfigurer;
import org.axonframework.eventhandling.PropagatingErrorHandler;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Configuration;

@Configuration
public class AxonConfig {
    @Autowired
    public void configure(EventProcessingConfigurer cfg) {
        cfg.registerDefaultErrorHandler(c -> PropagatingErrorHandler.instance());
    }
}