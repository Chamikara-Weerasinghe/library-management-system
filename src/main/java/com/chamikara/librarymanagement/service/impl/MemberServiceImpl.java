package com.chamikara.librarymanagement.service.impl;

import com.chamikara.librarymanagement.dto.MemberFormDto;
import com.chamikara.librarymanagement.entity.Member;
import com.chamikara.librarymanagement.enums.LoanStatus;
import com.chamikara.librarymanagement.enums.MemberStatus;
import com.chamikara.librarymanagement.exception.BusinessRuleException;
import com.chamikara.librarymanagement.exception.DuplicateResourceException;
import com.chamikara.librarymanagement.exception.ResourceNotFoundException;
import com.chamikara.librarymanagement.repository.LoanRepository;
import com.chamikara.librarymanagement.repository.MemberRepository;
import com.chamikara.librarymanagement.service.MemberService;
import com.chamikara.librarymanagement.util.MembershipNumberGenerator;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Arrays;
import java.util.List;

@Service
@Transactional
public class MemberServiceImpl implements MemberService {

    private final MemberRepository memberRepository;
    private final LoanRepository loanRepository;

    public MemberServiceImpl(MemberRepository memberRepository, LoanRepository loanRepository) {
        this.memberRepository = memberRepository;
        this.loanRepository = loanRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public Page<Member> searchMembers(String keyword, MemberStatus status, Pageable pageable) {
        return memberRepository.searchMembers(keyword, status, pageable);
    }

    @Override
    @Transactional(readOnly = true)
    public Member findById(Long id) {
        return memberRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Member not found with id: " + id));
    }

    @Override
    public Member createMember(MemberFormDto dto) {
        if (memberRepository.existsByEmail(dto.getEmail())) {
            throw new DuplicateResourceException("A member with email " + dto.getEmail() + " already exists");
        }
        Member member = new Member();
        Long maxId = memberRepository.findMaxId();
        member.setMembershipNumber(MembershipNumberGenerator.generate(maxId));
        mapToEntity(member, dto);
        return memberRepository.save(member);
    }

    @Override
    public Member updateMember(Long id, MemberFormDto dto) {
        Member member = findById(id);
        if (!member.getEmail().equals(dto.getEmail()) && memberRepository.existsByEmail(dto.getEmail())) {
            throw new DuplicateResourceException("A member with email " + dto.getEmail() + " already exists");
        }
        mapToEntity(member, dto);
        return memberRepository.save(member);
    }

    @Override
    public void deleteMember(Long id) {
        Member member = findById(id);
        if (loanRepository.existsByMemberIdAndStatusIn(id, Arrays.asList(LoanStatus.BORROWED, LoanStatus.OVERDUE))) {
            throw new BusinessRuleException("Cannot delete member with active loans");
        }
        memberRepository.delete(member);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Member> findRecentMembers() {
        return memberRepository.findTop5ByOrderByCreatedAtDesc();
    }

    @Override
    @Transactional(readOnly = true)
    public List<Member> searchActiveMembers(String keyword) {
        return memberRepository.searchActiveMembers(keyword);
    }

    @Override
    @Transactional(readOnly = true)
    public long countTotalMembers() {
        return memberRepository.count();
    }

    @Override
    @Transactional(readOnly = true)
    public long countActiveMembers() {
        return memberRepository.countByStatus(MemberStatus.ACTIVE);
    }

    private void mapToEntity(Member member, MemberFormDto dto) {
        member.setFullName(dto.getFullName());
        member.setEmail(dto.getEmail());
        member.setPhoneNumber(dto.getPhoneNumber());
        member.setAddress(dto.getAddress());
        member.setJoinedDate(dto.getJoinedDate());
        member.setStatus(dto.getStatus());
    }
}
