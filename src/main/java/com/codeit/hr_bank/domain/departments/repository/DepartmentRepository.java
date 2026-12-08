package com.codeit.hr_bank.domain.departments.repository;

import com.codeit.hr_bank.domain.departments.entity.Department;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

//JPA를 사용하면 공짜로 생기는 메서드: save(), findById(), findAll(), deleteById(), existsById(), count() 등
public interface DepartmentRepository extends JpaRepository<Department, Long> {
    //부서명 중복 여부
    // DB의 departments 테이블에서 name 칸이 "개발팀"인 줄이 있나? → true / false
    //[등록용] 이 이름을 쓰는 부서가 하나라도 있는지
    boolean existsByName(String name);

    // [수정용] 이 이름을 쓰는 부서 중에 나(id) 말고 다른 부서가 있나?
    boolean existsByNameAndIdNot(String name, Long id);

}
