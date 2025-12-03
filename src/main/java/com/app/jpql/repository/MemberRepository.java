package com.app.jpql.repository;

import com.app.jpql.domain.Member;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface MemberRepository extends JpaRepository<Member, Long> {
    public Member save(Member member);

    public Optional<Member> findById(long id);

    public Optional<Member> findByIdAndMemberName(long id, String memberName);

}
