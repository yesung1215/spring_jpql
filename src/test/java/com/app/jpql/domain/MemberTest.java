package com.app.jpql.domain;

import com.app.jpql.domain.embedded.Address;
import com.querydsl.jpa.impl.JPAQuery;
import com.querydsl.jpa.impl.JPAQueryFactory;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.Root;
import lombok.extern.slf4j.Slf4j;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.annotation.Commit;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
@SpringBootTest @Slf4j
@Transactional @Commit
class MemberTest {

    @PersistenceContext
    EntityManager entityManager;

    @Test
    public void saveTests(){
        Member member1 =  new Member();
        Address address1 = new Address("서울시 종로구", "1011호", "11331");
        member1.setMemberName("홍길동");
        member1.setAddress(address1);

        entityManager.persist(member1);

        Member member2 =  new Member();
        Address address2 = new Address("경기도 하남시", "1070호", "14411");
        member2.setMemberName("장보고");
        member2.setAddress(address2);

        entityManager.persist(member2);

    }

    @Test
    public void jpqlTest(){
//        String query = "SELECT m FROM Member m " +
//                "WHERE m.address.memberAddress LIKE :memberAddress";
//
//        List<Member> resultList = entityManager
//                .createQuery(query, Member.class)
//                .setParameter("memberAddress", "%하남%")
//                .getResultList();

        String query2 = "SELECT * FROM TBL_MEMBER WHERE MEMBER_ADDRESS LIKE '%하남%'";

        List<Member> resultList2 = entityManager
                .createNativeQuery(query2, Member.class)
                .getResultList();

        resultList2.stream().map(Member::toString).forEach(log::info);

    }

    // criteria
    @Test
    public void jpqlTest2(){
        CriteriaBuilder criteriaBuilder = entityManager.getCriteriaBuilder();
        CriteriaQuery<Member> query = criteriaBuilder.createQuery(Member.class);
        Root<Member> m = query.from(Member.class);

        CriteriaQuery<Member> criteriaQuery = query
                .select(m)
                .where(criteriaBuilder.equal(m.get("memberName"), "장보고"));

        List<Member> resultList = entityManager.createQuery(criteriaQuery).getResultList();
        for(Member member : resultList){
            log.info("member:{}", member);
        }
    }

    @Test
    public void queryDSL(){
        JPAQueryFactory jpaQueryFactory = new JPAQueryFactory(entityManager);

        // 스태틱 기본 객체
        QMember member = QMember.member;

        JPAQuery<Member> query = jpaQueryFactory
                .selectFrom(member)
                .where(member.address.memberAddress.like("%하남%"))
                .orderBy(member.id.desc());

        // 쿼리 실행
        List<Member> members = query.fetch();
        log.info("members:{}", members);
    }

    // queryDSL 사용
    // Zipcode가 11331에 해당하는 유저의 이름 출력
    @Test
    public void queryDSL2(){
        JPAQueryFactory jpaQueryFactory = new JPAQueryFactory(entityManager);

        QMember member = QMember.member;

        JPAQuery<Member> query = jpaQueryFactory
                .selectFrom(member)
                .where(member.address.memberZipcode.eq("11331"));

        List<Member> members = query.fetch();
        log.info("members:{}", members);
    }

    @Test
    public void boardInsertTest(){
        Member foundMember = entityManager.find(Member.class, 1L);
        Board board = new Board();
        board.setBoardTitle("관계형 JOIN 테스트 해보기!");
        board.setBoardContent("단계별로 배우는 JPA!");
        board.setMember(foundMember);
        entityManager.persist(board);
    }

    @Test
    public void boardJoinTest(){
//        String query1 = "SELECT b FROM Board b JOIN b.member m WHERE m.memberName = :memberName";
//        List<Board> resultList = entityManager
//                .createQuery(query1, Board.class)
//                .setParameter("memberName", "홍길동")
//                .getResultList();
//
//        log.info("resultList:{}", resultList);

//        String query1 = "SELECT b FROM Board b JOIN b.member m ON m.memberName = :memberName";
//        List<Board> resultList = entityManager
//                .createQuery(query1, Board.class)
//                .setParameter("memberName", "홍길동")
//                .getResultList();
//
//        log.info("resultList:{}", resultList);

        String query1 = "SELECT b FROM Board b LEFT JOIN b.member m ON m.memberName = :memberName";
        List<Board> resultList = entityManager
                .createQuery(query1, Board.class)
                .setParameter("memberName", "홍길동")
                .getResultList();

        log.info("resultList:{}", resultList);
    }

    // fetch join
    @Test @DisplayName("fetch join")
    public void fetchJoinTest(){

        Board board = entityManager.find(Board.class, 1L);

        String memberName = board.getMember().getMemberName();
        log.info("memberName:{}", memberName);

    }

    @Test
    public void queryDSLTests2(){
        JPAQueryFactory jpaQueryFactory = new JPAQueryFactory(entityManager);
        QMember member = QMember.member;
        QBoard board = QBoard.board;

        List<Member> members = jpaQueryFactory
                .select(member)
                .from(member)
                .join(member.boards, board)
                .fetch();

        members.forEach((member1) -> {
            log.info("member:{}", member1);
        });

        QMember member2 = new QMember("m");
        QBoard board2 = new QBoard("b");

        List<Member> memberList = jpaQueryFactory
                .select(member2)
                .from(member2)
                .leftJoin(member2.boards, board2)
                .where(member2.id.eq(2L))
                .orderBy(member2.id.desc())
                .fetch();

        log.info("memberList:{}", memberList);
    }

    @Test
    public void queryDSLTests3(){
        // 페이징 처리
        JPAQueryFactory jpaQueryFactory = new JPAQueryFactory(entityManager);
        QMember member = QMember.member;
        QBoard board = QBoard.board;

        List<Member> memberList = jpaQueryFactory
                .select(member)
                .from(member)
                .leftJoin(member.boards, board).fetchJoin()
                .orderBy(member.id.desc())
                .offset(0).limit(10)
                .fetch();

        log.info("memberList:{}", memberList);
    }

}