package com.codeit.hr_bank.domain;

import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@Transactional
class BaseEntityAuditingTests {

    @Autowired
    private EntityManager entityManager;

    @Test
    void recordsCreationAndUpdateTimes() {
        Department department = Department.builder()
                .name("개발팀")
                .establishedDate(LocalDate.of(2026, 1, 1))
                .build();

        entityManager.persist(department);
        entityManager.flush();
        entityManager.refresh(department);

        Instant createdAt = department.getCreatedAt();
        Instant updatedAt = department.getUpdatedAt();
        assertNotNull(createdAt);
        assertNotNull(updatedAt);

        department.update("플랫폼팀", null, null);
        entityManager.flush();
        entityManager.refresh(department);

        assertEquals(createdAt, department.getCreatedAt());
        assertTrue(department.getUpdatedAt().isAfter(updatedAt));
    }
}
