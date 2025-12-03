package com.app.jpql.domain;

import com.app.jpql.domain.embedded.Address;
import jakarta.persistence.*;
import lombok.*;

import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "TBL_MEMBER")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@ToString(exclude = {
        "boards"
})
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
@SequenceGenerator(
        name = "SEQ_MEMBER_GENERATOR",
        sequenceName = "SEQ_MEMBER",
        allocationSize = 1
)
public class Member {
    @Id
    @GeneratedValue(strategy = GenerationType.AUTO, generator = "SEQ_MEMBER_GENERATOR")
    @EqualsAndHashCode.Include
    private Long id;
    private String memberName;

    // 임베디드 타입
    // 하나의 타입으로 묶어서 사용
    private Address address;

    @OneToMany(mappedBy = "member")
    private List<Board> boards;

    {
        boards = new ArrayList<>();
    }

}
