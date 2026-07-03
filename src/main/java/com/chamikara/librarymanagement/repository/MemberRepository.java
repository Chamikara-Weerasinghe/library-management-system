package com.chamikara.librarymanagement.repository;

import com.chamikara.librarymanagement.entity.Member;
import com.chamikara.librarymanagement.enums.MemberStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface MemberRepository extends JpaRepository<Member, Long> {

    Optional<Member> findByEmail(String email);

    Optional<Member> findByMembershipNumber(String membershipNumber);

    boolean existsByEmail(String email);

    long countByStatus(MemberStatus status);

    @Query("SELECT COALESCE(MAX(m.id), 0) FROM Member m")
    Long findMaxId();

    @Query("SELECT m FROM Member m WHERE " +
           "(:keyword IS NULL OR :keyword = '' OR " +
           "LOWER(m.fullName) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
           "LOWER(m.membershipNumber) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
           "LOWER(m.email) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
           "LOWER(m.phoneNumber) LIKE LOWER(CONCAT('%', :keyword, '%'))) AND " +
           "(:status IS NULL OR m.status = :status)")
    Page<Member> searchMembers(@Param("keyword") String keyword,
                               @Param("status") MemberStatus status,
                               Pageable pageable);

    List<Member> findTop5ByOrderByCreatedAtDesc();

    @Query("SELECT m FROM Member m WHERE m.status = 'ACTIVE' AND " +
           "(:keyword IS NULL OR :keyword = '' OR " +
           "LOWER(m.fullName) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
           "LOWER(m.membershipNumber) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
           "LOWER(m.email) LIKE LOWER(CONCAT('%', :keyword, '%')))")
    List<Member> searchActiveMembers(@Param("keyword") String keyword);
}
