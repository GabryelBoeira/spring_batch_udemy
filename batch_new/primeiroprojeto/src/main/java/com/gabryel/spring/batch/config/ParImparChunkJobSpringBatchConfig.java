package com.gabryel.spring.batch.config;

import org.springframework.batch.core.job.Job;
import org.springframework.batch.core.job.builder.JobBuilder;
import org.springframework.batch.core.job.parameters.RunIdIncrementer;
import org.springframework.batch.core.repository.JobRepository;
import org.springframework.batch.core.step.Step;
import org.springframework.batch.core.step.builder.StepBuilder;
import org.springframework.batch.infrastructure.item.ItemWriter;
import org.springframework.batch.infrastructure.item.function.FunctionItemProcessor;
import org.springframework.batch.infrastructure.item.support.IteratorItemReader;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.transaction.PlatformTransactionManager;

import java.util.List;

@Configuration
public class ParImparChunkJobSpringBatchConfig {

    private final JobRepository jobRepository;
    private final PlatformTransactionManager transactionManager;

    public ParImparChunkJobSpringBatchConfig(JobRepository jobRepository, PlatformTransactionManager transactionManager) {
        this.jobRepository = jobRepository;
        this.transactionManager = transactionManager;
    }

    @Bean
    Job imprimeParEImparJob(Step imprimeParEImparStep) {
        return new JobBuilder("imprimeParEImparJob", jobRepository)
                .start(imprimeParEImparStep)
                .incrementer(new RunIdIncrementer())
                .build();
    }

    @Bean
    Step imprimeParEImparStep() {
        return new StepBuilder("imprimeParEImparStep", jobRepository)
                .<Integer, String>chunk(1)
                .transactionManager(transactionManager)
                .reader(parImparReader())
                .processor(parImparProcessor())
                .writer(parImparWriter())
                .build();
    }

    // Leitura: entrega os números de 0 a 9, um por vez.
    IteratorItemReader<Integer> parImparReader() {
        List<Integer> numberList = List.of(0, 1, 2, 3, 4, 5, 6, 7, 8, 9);

        return new IteratorItemReader<>(numberList.iterator());
    }

    // Processamento: transforma o número em um texto dizendo se é par ou ímpar.
    FunctionItemProcessor<Integer, String> parImparProcessor() {
        return new FunctionItemProcessor<>(item -> item % 2 == 0 ? ("Item é Par: " + item) : ("Item é Impar " + item));
    }

    // Escrita: imprime no console os itens do chunk.
    ItemWriter<String> parImparWriter() {
        return items -> items.forEach(System.out::println);
    }

}
