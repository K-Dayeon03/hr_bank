package com.codeit.hr_bank.domain.change_logs.repository;

import com.codeit.hr_bank.domain.change_logs.dto.request.ChangeLogSearchRequest;
import com.codeit.hr_bank.domain.change_logs.entity.ChangeLog;
import com.codeit.hr_bank.domain.change_logs.entity.ChangeLogType;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.Path;
import jakarta.persistence.criteria.Predicate;
import org.springframework.data.jpa.domain.Specification;

import java.time.LocalDateTime;
import java.time.format.DateTimeParseException;

/**
 * 수정 이력 검색 조건 블록 모음
 * - root.get("...")에는 요청 DTO 이름이 아니라 "엔티티 필드 이름"을 쓴다
 * - 응답의 at(수정 일시) = 엔티티의 createdAt (BaseEntity에서 물려받음)
 */
public class ChangeLogSpecification {

    // 사번 부분 일치
    public static Specification<ChangeLog> employeeNumberContains(String employeeNumber) {
        return (root, query, cb) -> isBlank(employeeNumber)
                ? null
                : cb.like(root.get("employeeNumber"), "%" + employeeNumber + "%");
    }

    // 유형 정확히 일치 (CREATED / UPDATED / DELETED)
    public static Specification<ChangeLog> typeEquals(ChangeLogType type) {
        return (root, query, cb) -> type == null
                ? null
                : cb.equal(root.get("type"), type);
    }

    // 메모 부분 일치
    public static Specification<ChangeLog> memoContains(String memo) {
        return (root, query, cb) -> isBlank(memo)
                ? null
                : cb.like(root.get("memo"), "%" + memo + "%");
    }

    // IP 주소 부분 일치
    public static Specification<ChangeLog> ipAddressContains(String ipAddress) {
        return (root, query, cb) -> isBlank(ipAddress)
                ? null
                : cb.like(root.get("ipAddress"), "%" + ipAddress + "%");
    }

    // 수정 일시 이후 (그 시각 포함: >=)
    public static Specification<ChangeLog> atFrom(LocalDateTime from) {
        return (root, query, cb) -> from == null
                ? null
                : cb.greaterThanOrEqualTo(root.get("createdAt"), from);
    }

    // 수정 일시 이전 (그 시각 포함: <=)
    public static Specification<ChangeLog> atTo(LocalDateTime to) {
        return (root, query, cb) -> to == null
                ? null
                : cb.lessThanOrEqualTo(root.get("createdAt"), to);
    }

    // 이전 페이지 마지막 요소 다음부터 (정렬 기준: ipAddress / at)
    public static Specification<ChangeLog> afterCursor(ChangeLogSearchRequest request) {
        return (root, query, cb) -> {
            if (request.cursor() == null || request.idAfter() == null) {
                return null;  // 첫 페이지
            }
            if ("ipAddress".equals(request.sortField())) {
                return cursorCondition(cb, root.get("ipAddress"), request.cursor(),
                        root.get("id"), request.idAfter(), request.isAsc());
            }
            // 기본: 수정 일시 (커서 글자 "2026-12-25T22:51:00"을 날짜+시간으로 바꿔서 비교)
            return cursorCondition(cb, root.get("createdAt"),parseDate(request.cursor()),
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
    private static LocalDateTime parseDate(String cursor) {
        try {
            return LocalDateTime.parse(cursor);
        } catch (DateTimeParseException e) {
            throw new IllegalArgumentException("cursor 형식이 올바르지 않습니다: " + cursor);
        }
    }
}