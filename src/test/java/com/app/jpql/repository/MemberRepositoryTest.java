package com.app.jpql.repository;

import com.app.jpql.domain.Member;
import com.app.jpql.domain.embedded.Address;
import lombok.extern.slf4j.Slf4j;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.annotation.Commit;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
@SpringBootTest @Slf4j
@Transactional @Commit
class MemberRepositoryTest {

    @Autowired
    private MemberRepository memberRepository;

    @Test
    public void memberSaveTest(){
        Member member = new Member();
        Address address = new Address();
        address.setMemberAddress("경기도 구리");
        address.setMemberAddressDetail("1111호");
        address.setMemberZipcode("12312");
        member.setMemberName("김길동");
        member.setAddress(address);

        Member savedMember = memberRepository.save(member);
    }

    @Test
    public void findByIdTest(){
        Optional<String> member = memberRepository.findById(1L).map(Member::toString);
        member.ifPresent(log::info);
    }

    @Test
    public void findByIdAndMemberNameTest(){
        Optional<String> member = memberRepository
                .findByIdAndMemberName(1L, "홍길동")
                .map(Member::toString);

        member.ifPresent(log::info);
    }

}