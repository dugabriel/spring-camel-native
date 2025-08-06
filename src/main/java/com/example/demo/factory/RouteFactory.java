package com.example.demo.factory;

import com.example.demo.processor.ProcessorFive;
import com.example.demo.processor.ProcessorFour;
import com.example.demo.processor.ProcessorOne;
import com.example.demo.processor.ProcessorThree;
import com.example.demo.processor.ProcessorTwo;
import org.apache.camel.builder.RouteBuilder;
import org.springframework.stereotype.Component;

@Component
public class RouteFactory {

    private final ProcessorOne processorOne;
    private final ProcessorTwo processorTwo;
    private final ProcessorThree processorThree;
    private final ProcessorFour processorFour;
    private final ProcessorFive processorFive;

    public RouteFactory(ProcessorOne processorOne, ProcessorTwo processorTwo,
                       ProcessorThree processorThree, ProcessorFour processorFour,
                       ProcessorFive processorFive) {
        this.processorOne = processorOne;
        this.processorTwo = processorTwo;
        this.processorThree = processorThree;
        this.processorFour = processorFour;
        this.processorFive = processorFive;
    }

    public RouteBuilder createSequentialProcessorsRoute(String routeName) {
        return new RouteBuilder() {
            @Override
            public void configure() throws Exception {
                from("direct:" + routeName)
                    .routeId(routeName)
                    .log("Starting sequential processing with 5 processors...")
                    .process(processorOne)
                    .process(processorTwo)
                    .process(processorThree)
                    .process(processorFour)
                    .process(processorFive)
                    .log("Processing completed: ${body}")
                    .setHeader("Content-Type", constant("application/json"))
                    .setBody(simple("{\"status\":\"success\",\"message\":\"${body}\",\"timestamp\":\"${date:now:yyyy-MM-dd HH:mm:ss}\"}"));
            }
        };
    }
}