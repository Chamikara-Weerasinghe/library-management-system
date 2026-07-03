package com.chamikara.librarymanagement.service;

import com.chamikara.librarymanagement.dto.MemberFormDto;
import com.chamikara.librarymanagement.entity.Member;
import com.chamikara.librarymanagement.enums.MemberStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;

public interface MemberService {

    Page<Member> searchMembers(String keyword, MemberStatus status, Pageable pageable);

    Member findById(Long id);

    Member createMember(MemberFormDto dto);

    Member updateMember(Long id, MemberFormDto dto);

    void deleteMember(Long id);

    List<Member> findRecentMembers();

    List<Member> searchActiveMembers(String keyword);

    long countTotalMembers();

    long countActiveMembers();
}
