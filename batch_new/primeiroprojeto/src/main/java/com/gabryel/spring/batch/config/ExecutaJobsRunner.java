package com.gabryel.spring.batch.config;

import org.springframework.batch.core.converter.DefaultJobParametersConverter;
import org.springframework.batch.core.job.Job;
import org.springframework.batch.core.job.parameters.JobParameters;
import org.springframework.batch.core.job.parameters.JobParametersBuilder;
import org.springframework.batch.core.launch.JobOperator;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

import java.util.Properties;

/**
 * Executa os dois jobs em sequência ao iniciar a aplicação.
 * Só é usada com spring.batch.job.enabled=false, pois o Spring Boot inicia apenas um job sozinho.
 */
@Component
@ConditionalOnProperty(name = "spring.batch.job.enabled", havingValue = "false")
public class ExecutaJobsRunner implements ApplicationRunner {

    private final JobOperator jobOperator;
    private final Job imprimeOlaJob;
    private final Job imprimeParEImparJob;

    public ExecutaJobsRunner(JobOperator jobOperator, Job imprimeOlaJob, Job imprimeParEImparJob) {
        this.jobOperator = jobOperator;
        this.imprimeOlaJob = imprimeOlaJob;
        this.imprimeParEImparJob = imprimeParEImparJob;
    }

    @Override
    public void run(ApplicationArguments args) throws Exception {
        jobOperator.start(imprimeOlaJob, lerParametros(args));
        // Este job tem RunIdIncrementer, que gera os próprios parâmetros
        jobOperator.start(imprimeParEImparJob, new JobParameters());
    }

    // Usa os dados informados (ex.: name=Gabryel) e um valor único, para poder executar várias vezes
    private JobParameters lerParametros(ApplicationArguments args) {
        Properties dados = StringUtils.splitArrayElementsIntoProperties(
                args.getNonOptionArgs().toArray(String[]::new), "=");

        return new JobParametersBuilder(
                new DefaultJobParametersConverter().getJobParameters(dados != null ? dados : new Properties()))
                .addLong("execucao", System.currentTimeMillis())
                .toJobParameters();
    }

}
