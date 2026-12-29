package com.gabryel.spring.batch.config;

import org.springframework.batch.core.job.Job;
import org.springframework.batch.core.job.parameters.RunIdIncrementer;
import org.springframework.batch.core.configuration.annotation.StepScope;
import org.springframework.batch.core.step.Step;
import org.springframework.batch.core.job.builder.JobBuilder;
import org.springframework.batch.core.repository.JobRepository;
import org.springframework.batch.core.step.builder.StepBuilder;
import org.springframework.batch.core.step.tasklet.Tasklet;
import org.springframework.batch.infrastructure.item.support.ListItemReader;
import org.springframework.batch.infrastructure.repeat.RepeatStatus;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.transaction.PlatformTransactionManager;

import java.util.Collections;

@Configuration
public class BatchConfig {

    private final JobRepository jobRepository;
    private final PlatformTransactionManager transactionManager;

    public BatchConfig(JobRepository jobRepository, PlatformTransactionManager transactionManager) {
        this.jobRepository = jobRepository;
        this.transactionManager = transactionManager;
    }

    @Bean
    Job arquivoDelimitadoJob(Step leituraArquivoDelimitadoStep) {
        return new JobBuilder("arquivoDelimitadoJob", jobRepository)
                .start(leituraArquivoDelimitadoStep)
                .incrementer(new RunIdIncrementer())
                .build();
    }

    @Bean
    Step leituraArquivoDelimitadoStep() {
        return new StepBuilder("leituraArquivoDelimitadoStep", jobRepository)
                .<String, String>chunk(1)
                .transactionManager(transactionManager)
                .reader(new ListItemReader<>(Collections.singletonList("Hello World!")))
                .processor(item -> item)
                .writer(items -> items.forEach(System.out::println))
                .build();
    }

    // Sem RunIdIncrementer: no Spring Batch 6, um job com incrementer ignora os parâmetros informados.
    @Bean
    Job imprimeOlaJob() {
        return new JobBuilder("imprimeOlaJob", jobRepository)
                .start(imprimeOlaStep())
                .build();
    }

    @Bean
    Step imprimeOlaStep() {
        return new StepBuilder("imprimeOlaStep", jobRepository)
                .tasklet(imprimeOlaTasklet(null, null), transactionManager)
                .build();
    }

    @Bean
    @StepScope
    Tasklet imprimeOlaTasklet(
            @Value("#{jobParameters['name']}") String name,
            @Value("#{jobParameters['saudacao'] ?: 'Olá Mundo'}") String saudacao) {

        return (contribution, chunkContext) -> {
            System.out.println(saudacao + " " + name);
            return RepeatStatus.FINISHED;
        };
    }

}
