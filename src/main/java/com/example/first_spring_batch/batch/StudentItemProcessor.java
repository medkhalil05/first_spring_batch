package com.example.first_spring_batch.batch;




import org.springframework.batch.infrastructure.item.ItemProcessor;
import org.springframework.stereotype.Component;

@Component
public class StudentItemProcessor
        implements ItemProcessor<Student, StudentResult> {

    @Override
    public StudentResult process(Student student) {

        double average = (student.getMath()
                        + student.getJava()
                        + student.getDb()) / 3;

        StudentResult result = new StudentResult();
        result.setName(student.getName());
        result.setAverage(average);
        result.setResult(average >= 10 ? "Admis" : "Ajourné");

        return result;
    }
}

