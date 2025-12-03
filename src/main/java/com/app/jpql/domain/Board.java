package com.app.jpql.domain;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "TBL_BOARD")
@Getter @Setter
@NoArgsConstructor @AllArgsConstructor
@ToString @EqualsAndHashCode(onlyExplicitlyIncluded = true)
@SequenceGenerator(
        name = "SEQ_BOARD_GENERATOR",
        sequenceName = "SEQ_BOARD",
        allocationSize = 1
)
public class Board {
    @Id @GeneratedValue(strategy = GenerationType.AUTO, generator = "SEQ_BOARD_GENERATOR")
    @EqualsAndHashCode.Include
    @JoinColumn(name = "BOARD_ID")
    private Long id;
    private String boardTitle;
    private String boardContent;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "MEMBER_ID")
    private Member member;
}
