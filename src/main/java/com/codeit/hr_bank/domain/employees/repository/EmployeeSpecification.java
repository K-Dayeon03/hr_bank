package com.codeit.hr_bank.domain.employees.repository;

import com.codeit.hr_bank.domain.employees.dto.request.EmployeeSearchRequest;
import com.codeit.hr_bank.domain.employees.entity.Employee;
import com.codeit.hr_bank.domain.employees.entity.EmployeeStatus;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.Path;
import jakarta.persistence.criteria.Predicate;
import org.springframework.data.jpa.domain.Specification;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;

/**
 * 직원 검색 조건 블록 모음
 * - 블록마다 규칙은 같다: 값이 없으면 null(조건 없음), 있으면 조건
 * - 서비스에서 .and()로 필요한 블록을 이어 붙인다
 */
public class EmployeeSpecification {

    // 이름 또는 이메일 부분 일치 (부서의 nameOrDescription과 같은 모양)
    public static Specification<Employee> nameOrEmailContains(String keyword) {
        return (root, query, cb) -> {
            if (keyword == null || keyword.isBlank()) {
                return null;
            }
            String pattern = "%" + keyword + "%";
            return cb.or(
                    cb.like(root.get("name"), pattern),
                    cb.like(root.get("email"), pattern)
            );
        };
    }

    // 사원번호 부분 일치
    public static Specification<Employee> employeeNumberContains(String employeeNumber) {
        return (root, query, cb) -> isBlank(employeeNumber)
                ? null
                : cb.like(root.get("employeeNumber"), "%" + employeeNumber + "%");
    }

    // 부서 이름 부분 일치
    // 직원 테이블엔 부서 "이름"이 없어서 부서 테이블로 건너가야(join) 한다
    public static Specification<Employee> departmentNameContains(String departmentName) {
        return (root, query, cb) -> isBlank(departmentName)
                ? null
                : cb.like(root.join("department").get("name"), "%" + departmentName + "%");
    }

    // 직함 부분 일치
    public static Specification<Employee> positionContains(String position) {
        return (root, query, cb) -> isBlank(position)
                ? null
                : cb.like(root.get("position"), "%" + position + "%");
    }

    // 입사일 이후 (그날 포함: >=)
    public static Specification<Employee> hireDateFrom(LocalDate from) {
        return (root, query, cb) -> from == null
                ? null
                : cb.greaterThanOrEqualTo(root.get("hireDate"), from);
    }

    // 입사일 이전 (그날 포함: <=)
    public static Specification<Employee> hireDateTo(LocalDate to) {
        return (root, query, cb) -> to == null
                ? null
                : cb.lessThanOrEqualTo(root.get("hireDate"), to);
    }

    // 상태가 정확히 같은 직원 (부분 일치가 아니라 equal)
    public static Specification<Employee> statusEquals(EmployeeStatus status) {
        return (root, query, cb) -> status == null
                ? null
                : cb.equal(root.get("status"), status);
    }

    // 이전 페이지 마지막 요소 다음부터 (부서 것과 같고, 정렬 기준만 3개)
    public static Specification<Employee> afterCursor(EmployeeSearchRequest request) {
        return (root, query, cb) -> {
            if (request.cursor() == null || request.idAfter() == null) {
                return null;  // 첫 페이지
            }
            if ("employeeNumber".equals(request.sortField())) {
                return cursorCondition(cb, root.get("employeeNumber"), request.cursor(),
                        root.get("id"), request.idAfter(), request.isAsc());
            }
            if ("hireDate".equals(request.sortField())) {
                // 커서 글자 "2024-01-01"을 날짜로 바꿔서 비교
                return cursorCondition(cb, root.get("hireDate"), parseDate(request.cursor()),
                        root.get("id"), request.idAfter(), request.isAsc());
            }
            // 기본: 이름
            return cursorCondition(cb, root.get("name"), request.cursor(),
                    root.get("id"), request.idAfter(), request.isAsc());
        };
    }

    // (정렬값 > 커서) 또는 (정렬값 = 커서 그리고 id > idAfter)   ← 오름차순
    // (정렬값 < 커서) 또는 (정렬값 = 커서 그리고 id < idAfter)   ← 내림차순
    private static <Y extends Comparable<? super Y>> Predicate cursorCondition(
            CriteriaBuilder cb, Path<Y> field, Y cursorValue,
            Path<Long> id, Long idAfter, boolean asc) {
        if (asc) {
            return cb.or(
                    cb.greaterThan(field, cursorValue),
                    cb.and(cb.equal(field, cursorValue), cb.greaterThan(id, idAfter)));
        }
        return cb.or(
                cb.lessThan(field, cursorValue),
                cb.and(cb.equal(field, cursorValue), cb.lessThan(id, idAfter)));
    }

    // 빈 값 검사 도우미 (null이거나 공백뿐이면 true)
    private static boolean isBlank(String value) {
        return value == null || value.isBlank();
    }
    // 커서 글자를 날짜로 바꾸는 도우미 (형식이 틀리면 400이 되도록 바꿔 던짐)
    private static LocalDate parseDate(String cursor) {
        try {
            return LocalDate.parse(cursor);
        } catch (DateTimeParseException e) {
            throw new IllegalArgumentException("cursor 형식이 올바르지 않습니다: " + cursor);
        }
    }
}