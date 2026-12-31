package com.udemy.primeiroprojetospringbatch.job;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.batch.core.Job;
import org.springframework.batch.core.Step;
import org.springframework.batch.core.configuration.annotation.EnableBatchProcessing;
import org.springframework.batch.core.configuration.annotation.JobBuilderFactory;
import org.springframework.batch.core.configuration.annotation.StepBuilderFactory;
import org.springframework.batch.core.launch.support.RunIdIncrementer;
import org.springframework.batch.item.ItemWriter;
import org.springframework.batch.item.function.FunctionItemProcessor;
import org.springframework.batch.item.support.IteratorItemReader;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.Arrays;
import java.util.List;

@Configuration
@EnableBatchProcessing
public class ParImparChunkJobSpringBatchConfig {

    private static final Logger log = LoggerFactory.getLogger(ParImparChunkJobSpringBatchConfig.class);

    private final JobBuilderFactory jobBuilderFactory;
    private final StepBuilderFactory stepBuilderFactory;

    public ParImparChunkJobSpringBatchConfig(JobBuilderFactory jobBuilderFactory, StepBuilderFactory stepBuilderFactory) {
        this.jobBuilderFactory = jobBuilderFactory;
        this.stepBuilderFactory = stepBuilderFactory;
    }

    // Job com uma única etapa. O RunIdIncrementer permite executar várias vezes.
    @Bean
    public Job imprimeParEImparJob() {
        return jobBuilderFactory
                .get("imprimeParEImparJob")
                .start(imprimeParEImparStep())
                .incrementer(new RunIdIncrementer())
                .build();
    }

    /**
     * Step em chunk: processa os dados em blocos, em vez de tudo de uma vez.
     *
     * 1. reader: lê um item por vez até completar o tamanho do chunk
     * 2. processor: transforma cada item lido (aqui, Integer em String)
     * 3. writer: recebe a lista do bloco e escreve tudo junto
     *
     * Cada chunk tem sua própria transação (commit), e o ciclo se repete até o reader retornar null.
     * Em <Integer, String>chunk(1): entra Integer, sai String, em blocos de 1 item.
     */
    @Bean
    public Step imprimeParEImparStep() {
        return stepBuilderFactory
                .get("imprimeParEImparStep")
                .<Integer, String>chunk(1)
                .reader(parImparReader())
                .processor(parImparProcessor())
                .writer(parImparWriter())
                .build();
    }

    // Leitura: entrega os números de 0 a 9, um por vez.
    IteratorItemReader<Integer> parImparReader() {
        List<Integer> numberList = Arrays.asList(0, 1, 2, 3, 4, 5, 6, 7, 8, 9);

        return new IteratorItemReader<>(numberList.iterator());
    }


    // Processamento: transforma o número em um texto dizendo se é par ou ímpar.
    FunctionItemProcessor<Integer, String> parImparProcessor() {

        return new FunctionItemProcessor<>(item -> item % 2 == 0 ? ("Item é Par: " + item) : ("Item é Impar " + item));
    }

    // Escrita: registra no log os itens do chunk.
    ItemWriter<String> parImparWriter(){
        return items -> items.forEach(log::info);
    }

}
