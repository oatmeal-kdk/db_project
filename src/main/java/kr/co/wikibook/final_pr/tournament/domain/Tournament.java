package kr.co.wikibook.final_pr.tournament.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import java.time.LocalDateTime;
import kr.co.wikibook.final_pr.user.domain.User;

@Entity
public class Tournament {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 100)
    private String title;

    @Column(nullable = false, length = 50)
    private String game;

    @Column(columnDefinition = "TEXT")
    private String description;

    @Column(nullable = false)
    private Integer maxParticipants;

    private Integer teamSize;

    private Integer maxTeams;

    @Column(nullable = false)
    private LocalDateTime startTime;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private TournamentStatus status;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "creator_id", nullable = false)
    private User creator;

    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(nullable = false)
    private LocalDateTime updatedAt;

    protected Tournament() {
    }

    private Tournament(
            String title,
            String game,
            String description,
            Integer maxParticipants,
            Integer teamSize,
            Integer maxTeams,
            LocalDateTime startTime,
            TournamentStatus status,
            User creator
    ) {
        this.title = title;
        this.game = game;
        this.description = description;
        this.maxParticipants = maxParticipants;
        this.teamSize = teamSize;
        this.maxTeams = maxTeams;
        this.startTime = startTime;
        this.status = status;
        this.creator = creator;
    }

    public static Tournament create(
            String title,
            String game,
            String description,
            Integer maxParticipants,
            Integer teamSize,
            Integer maxTeams,
            LocalDateTime startTime,
            TournamentStatus status,
            User creator
    ) {
        return new Tournament(title, game, description, maxParticipants, teamSize, maxTeams, startTime, status, creator);
    }

    public void update(
            String title,
            String game,
            String description,
            Integer maxParticipants,
            Integer teamSize,
            Integer maxTeams,
            LocalDateTime startTime,
            TournamentStatus status
    ) {
        this.title = title;
        this.game = game;
        this.description = description;
        this.maxParticipants = maxParticipants;
        this.teamSize = teamSize;
        this.maxTeams = maxTeams;
        this.startTime = startTime;
        this.status = status;
    }

    @PrePersist
    void prePersist() {
        LocalDateTime now = LocalDateTime.now();
        createdAt = now;
        updatedAt = now;
    }

    @PreUpdate
    void preUpdate() {
        updatedAt = LocalDateTime.now();
    }

    public Long getId() {
        return id;
    }

    public String getTitle() {
        return title;
    }

    public String getGame() {
        return game;
    }

    public String getDescription() {
        return description;
    }

    public Integer getMaxParticipants() {
        return maxParticipants;
    }

    public Integer getTeamSize() {
        return teamSize;
    }

    public Integer getMaxTeams() {
        return maxTeams;
    }

    public LocalDateTime getStartTime() {
        return startTime;
    }

    public TournamentStatus getStatus() {
        return status;
    }

    public User getCreator() {
        return creator;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }
}
