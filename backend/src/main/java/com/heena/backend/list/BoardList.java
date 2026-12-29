package com.heena.backend.list;

import com.heena.backend.board.Board;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

@Entity
@Table(name = "lists")
public class BoardList {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "board_id")
    private Board board;

    @Column(nullable = false)
    private String title;

    @Column(nullable = false)
    private Long position;

    protected BoardList() {}

    public BoardList(Board board, String title, Long position) {
        this.board = board;
        this.title = title;
        this.position = position;
    }

    public void setPosition(Long position) { this.position = position; }
    public Board getBoard() { return board; }
    public Long getId() { return id; }
    public String getTitle() { return title; }
    public Long getPosition() { return position; }
}