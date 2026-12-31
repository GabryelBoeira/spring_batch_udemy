package com.gabryel.spring.batch.imprimeola;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.batch.core.configuration.annotation.StepScope;
import org.springframework.batch.core.scope.context.ChunkContext;
import org.springframework.batch.core.step.StepContribution;
import org.springframework.batch.core.step.tasklet.Tasklet;
import org.springframework.batch.infrastructure.repeat.RepeatStatus;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Component
@StepScope
public class ImprimeOlaTasklet implements Tasklet {

    private static final Logger log = LoggerFactory.getLogger(ImprimeOlaTasklet.class);

    @Value("#{jobParameters['name'] ?: 'Spring Boot'}")
    private String name;

    @Value("#{jobParameters['saudacao'] ?: 'Olá Mundo'}")
    private String saudacao;

    @Override
    public RepeatStatus execute(StepContribution contribution, ChunkContext chunkContext) {
        log.info("{} {}", saudacao, name);
        return RepeatStatus.FINISHED;
    }

}
