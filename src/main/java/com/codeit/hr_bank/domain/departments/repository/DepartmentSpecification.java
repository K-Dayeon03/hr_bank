package com.codeit.hr_bank.domain.departments.repository;

import com.codeit.hr_bank.domain.departments.dto.request.DepartmentSearchRequest;
import com.codeit.hr_bank.domain.departments.entity.Department;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.Path;
import jakarta.persistence.criteria.Predicate;
import org.springframework.data.jpa.domain.Specification;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;

/**
 * specification 한 줄 이해하기
 * (root, query, cb) -> 조건
 */
public class DepartmentSpecification {
    //이름 또는 설명에 검색어가 들어 있는 부서
    public static Specification<Department> nameOrDescriptionContains(String keyword){
        return ((root, query, cb) -> {
            if (keyword == null || keyword.isBlank()){
                return null; //검색어 없으면 조건 없음 = 전체
            }
            //%개발% = "개발"이 어디든 들어 있으면 return
            String pattern = "%" + keyword + "%";
            return cb.or(
                    cb.like(root.get("name"), pattern),
                    cb.like(root.get("description"), pattern)
            );

        }
        );
    }
    // 이전 페이지 마지막 요소 다음부터
    public static Specification<Department> afterCursor(DepartmentSearchRequest request) {
        return (root, query, cb) -> {
            if (request.cursor() == null || request.idAfter() == null) {
                return null;  // 첫 페이지면 조건 없음
            }
            if ("name".equals(request.sortField())) {
                return cursorCondition(cb, root.get("name"), request.cursor(),
                        root.get("id"), request.idAfter(), request.isAsc());
            }
            // 기본: 설립일 정렬 (커서 글자 "2020-01-01"을 날짜로 바꿔서 비교)
            return cursorCondition(cb, root.get("establishedDate"),parseDate(request.cursor()),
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
    // 커서 글자를 날짜로 바꾸는 도우미 (형식이 틀리면 400이 되도록 바꿔 던짐)
    private static LocalDate parseDate(String cursor) {
        try {
            return LocalDate.parse(cursor);
        } catch (DateTimeParseException e) {
            throw new IllegalArgumentException("cursor 형식이 올바르지 않습니다: " + cursor);
        }
    }
}

