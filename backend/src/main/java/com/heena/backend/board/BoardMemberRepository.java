package com.heena.backend.board;

import java.util.List;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

public interface BoardMemberRepository extends JpaRepository<BoardMember, Long> {
    @EntityGraph(attributePaths = "board")
    List<BoardMember> findByUserIdOrderByIdAsc(Long userId);
}