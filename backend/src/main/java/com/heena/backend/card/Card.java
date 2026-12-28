package com.heena.backend.card;

import java.time.LocalDate;

import com.heena.backend.list.BoardList;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.Version;

@Entity
@Table(name = "cards")
public class Card {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "list_id")
    private BoardList list;

    @Column(nullable = false)
    private String title;

    @Column(length = 2000)
    private String description;

    @Column(name = "due_date")
    private LocalDate dueDate;

    @Column(nullable = false)
    private Long position;

    @Version
    private Long version;

    protected Card() {}

    public Card(BoardList list, String title, Long position) {
        this.list = list;
        this.title = title;
        this.position = position;
    }

    public void edit(String title, String description, LocalDate dueDate) {
        this.title = title;
        this.description = description;
        this.dueDate = dueDate;
    }

    public void moveTo(BoardList list, Long position) {
        this.list = list;
        this.position = position;
    }

    public void setPosition(Long position) { this.position = position; }
    public Long getId() { return id; }
    public BoardList getList() { return list; }
    public String getTitle() { return title; }
    public String getDescription() { return description; }
    public LocalDate getDueDate() { return dueDate; }
    public Long getPosition() { return position; }
    public Long getVersion() { return version; }
}