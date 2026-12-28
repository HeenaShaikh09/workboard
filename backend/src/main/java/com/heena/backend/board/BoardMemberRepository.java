package com.heena.backend.board;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

public interface BoardMemberRepository extends JpaRepository<BoardMember, Long> {
    @EntityGraph(attributePaths = "board")
    List<BoardMember> findByUserIdOrderByIdAsc(Long userId);
        Optional<BoardMember> findByBoardIdAndUserId(Long boardId, Long userId);
        List<BoardMember> findByBoardIdOrderByIdAsc(Long boardId);
}