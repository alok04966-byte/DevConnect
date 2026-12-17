package com.devconnect.DevConnect;

import com.devconnect.DevConnect.model.Skill;
import com.devconnect.DevConnect.repository.SkillRepository;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * Seeds baseline Skill catalog rows on startup when the skills table is empty.
 */
@Component
public class SkillDataInitializer implements ApplicationRunner {

    private final SkillRepository skillRepository;

    public SkillDataInitializer(SkillRepository skillRepository) {
        this.skillRepository = skillRepository;
    }

    @Override
    public void run(ApplicationArguments args) {
        if (skillRepository.count() > 0) {
            return;
        }
        skillRepository.saveAll(List.of(
                new Skill("Java", "Backend"),
                new Skill("Spring Boot", "Backend"),
                new Skill("PostgreSQL", "Database"),
                new Skill("React", "Frontend"),
                new Skill("TypeScript", "Frontend"),
                new Skill("Docker", "DevOps"),
                new Skill("Python", "Backend"),
                new Skill("Node.js", "Backend")
        ));
    }
}
