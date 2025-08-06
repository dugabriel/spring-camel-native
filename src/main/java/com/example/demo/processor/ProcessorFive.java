package com.example.demo.processor;

import org.apache.camel.Exchange;
import org.apache.camel.Processor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

@Component
public class ProcessorFive implements Processor {
    
    private static final Logger logger = LoggerFactory.getLogger(ProcessorFive.class);
    
    @Override
    public void process(Exchange exchange) throws Exception {
        logger.info("Processor Five executing...");
        Thread.sleep(50);
        String body = exchange.getIn().getBody(String.class);
        exchange.getIn().setBody(body + " -> Processed by Processor Five - COMPLETED!");
    }
}