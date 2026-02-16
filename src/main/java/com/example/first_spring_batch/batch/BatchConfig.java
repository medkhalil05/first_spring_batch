package com.example.first_spring_batch.batch;

import jakarta.persistence.EntityManagerFactory;
import org.springframework.batch.core.configuration.annotation.EnableBatchProcessing;
import org.springframework.batch.core.job.Job;
import org.springframework.batch.core.job.builder.JobBuilder;
import org.springframework.batch.core.step.Step;
import org.springframework.batch.core.step.builder.StepBuilder;
import org.springframework.batch.infrastructure.item.database.JpaItemWriter;
import org.springframework.batch.infrastructure.item.database.builder.JpaItemWriterBuilder;
import org.springframework.batch.infrastructure.item.file.FlatFileItemReader;
import org.springframework.batch.infrastructure.item.file.builder.FlatFileItemReaderBuilder;
import org.springframework.batch.infrastructure.item.file.mapping.BeanWrapperFieldSetMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.io.ClassPathResource;
import org.springframework.transaction.PlatformTransactionManager;

@Configuration
@EnableBatchProcessing
public class BatchConfig {

    @Autowired
    private EntityManagerFactory emf; // ✅ Injecté automatiquement par Spring Boot

    @Autowired
    private PlatformTransactionManager transactionManager;

    @Autowired
    private StudentItemProcessor processor;

    /* Job */
    @Bean
    public Job studentJob(org.springframework.batch.core.repository.JobRepository jobRepository) {
        return new JobBuilder("studentJob", jobRepository)
                .start(studentStep(jobRepository))
                .build();
    }

    /* Step */
    @Bean
    public Step studentStep(org.springframework.batch.core.repository.JobRepository jobRepository) {
        return new StepBuilder("studentStep", jobRepository)
                .<Student, StudentResult>chunk(5, transactionManager)
                .reader(reader())
                .processor(processor)
                .writer(writer())
                .build();
    }

    /* Reader CSV */
    @Bean
    public FlatFileItemReader<Student> reader() {
        return new FlatFileItemReaderBuilder<Student>()
                .name("studentItemReader")
                .resource(new ClassPathResource("students.csv"))
                .linesToSkip(1)
                .delimited()
                .names("name", "math", "java", "db")
                .fieldSetMapper(new BeanWrapperFieldSetMapper<Student>() {{
                    setTargetType(Student.class);
                }})
                .build();
    }

    /* Writer JPA */
    @Bean
    public JpaItemWriter<StudentResult> writer() {
        JpaItemWriter<StudentResult> writer = new JpaItemWriterBuilder<StudentResult>()
                .entityManagerFactory(emf)
                .build();
        return writer;
    }
}
