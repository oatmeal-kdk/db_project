package kr.co.wikibook.final_pr.tournament.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import java.time.LocalDateTime;
import kr.co.wikibook.final_pr.team.domain.Team;

@Entity
@Table(
        name = "tournament_entries",
        uniqueConstraints = {
                @UniqueConstraint(name = "uk_tournament_entries_tournament_team", columnNames = {"tournament_id", "team_id"})
        }
)
public class TournamentEntry {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "tournament_id", nullable = false)
    private Tournament tournament;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "team_id", nullable = false)
    private Team team;

    @Column(nullable = false, updatable = false)
    private LocalDateTime registeredAt;

    protected TournamentEntry() {
    }

    private TournamentEntry(Tournament tournament, Team team) {
        this.tournament = tournament;
        this.team = team;
    }

    public static TournamentEntry create(Tournament tournament, Team team) {
        return new TournamentEntry(tournament, team);
    }

    @PrePersist
    void prePersist() {
        registeredAt = LocalDateTime.now();
    }

    public Long getId() {
        return id;
    }

    public Tournament getTournament() {
        return tournament;
    }

    public Team getTeam() {
        return team;
    }

    public LocalDateTime getRegisteredAt() {
        return registeredAt;
    }
}
