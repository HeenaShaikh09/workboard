package com.heena.backend.board;

import jakarta.persistence.*;

@Entity
@Table(name = "board_members")
public class BoardMember {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "board_id")
    private Board board;

    @Column(name = "user_id", nullable = false)
    private Long userId;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Role role;

    protected BoardMember() {}

    public BoardMember(Board board, Long userId, Role role) {
        this.board = board;
        this.userId = userId;
        this.role = role;
    }

    public Board getBoard() { return board; }
    public Role getRole() { return role; }
    public Long getUserId() { return userId; }
    public void changeRole(Role role) { this.role = role; }
}