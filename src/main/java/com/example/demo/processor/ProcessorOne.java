package com.example.demo.processor;

import org.apache.camel.Exchange;
import org.apache.camel.Processor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

@Component
public class ProcessorOne implements Processor {
    
    private static final Logger logger = LoggerFactory.getLogger(ProcessorOne.class);
    
    @Override
    public void process(Exchange exchange) throws Exception {
        logger.info("Processor One executing...");
        Thread.sleep(50);
        exchange.getIn().setBody("Processed by Processor One");
    }
}