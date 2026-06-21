package kr.co.wikibook.final_pr.global.init;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import kr.co.wikibook.final_pr.team.domain.Team;
import kr.co.wikibook.final_pr.team.domain.TeamMember;
import kr.co.wikibook.final_pr.team.domain.TeamMemberRole;
import kr.co.wikibook.final_pr.team.repository.TeamMemberRepository;
import kr.co.wikibook.final_pr.team.repository.TeamRepository;
import kr.co.wikibook.final_pr.tournament.domain.Tournament;
import kr.co.wikibook.final_pr.tournament.domain.TournamentEntry;
import kr.co.wikibook.final_pr.tournament.domain.TournamentStatus;
import kr.co.wikibook.final_pr.tournament.repository.TournamentEntryRepository;
import kr.co.wikibook.final_pr.tournament.repository.TournamentRepository;
import kr.co.wikibook.final_pr.user.domain.User;
import kr.co.wikibook.final_pr.user.domain.UserRole;
import kr.co.wikibook.final_pr.user.repository.UserRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
@Profile("dev")
public class DataInitializer implements CommandLineRunner {

    private static final String TEST_PASSWORD = "1234";

    private final UserRepository userRepository;
    private final TournamentRepository tournamentRepository;
    private final TeamRepository teamRepository;
    private final TeamMemberRepository teamMemberRepository;
    private final TournamentEntryRepository tournamentEntryRepository;
    private final PasswordEncoder passwordEncoder;

    public DataInitializer(
            UserRepository userRepository,
            TournamentRepository tournamentRepository,
            TeamRepository teamRepository,
            TeamMemberRepository teamMemberRepository,
            TournamentEntryRepository tournamentEntryRepository,
            PasswordEncoder passwordEncoder
    ) {
        this.userRepository = userRepository;
        this.tournamentRepository = tournamentRepository;
        this.teamRepository = teamRepository;
        this.teamMemberRepository = teamMemberRepository;
        this.tournamentEntryRepository = tournamentEntryRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    @Transactional
    public void run(String... args) {
        saveUsers();
        saveTeams();
        saveTournaments();
        saveEntries();
    }

    private void saveUsers() {
        List<DummyUser> users = List.of(
                new DummyUser("admin@test.com", "관리자", UserRole.ADMIN),
                new DummyUser("user1@test.com", "Faker", UserRole.USER),
                new DummyUser("user2@test.com", "Deft", UserRole.USER),
                new DummyUser("user3@test.com", "Chovy", UserRole.USER),
                new DummyUser("user4@test.com", "Keria", UserRole.USER),
                new DummyUser("user5@test.com", "Canyon", UserRole.USER)
        );

        users.stream()
                .filter(user -> !userRepository.existsByEmail(user.email()))
                .map(user -> User.create(
                        user.email(),
                        passwordEncoder.encode(TEST_PASSWORD),
                        user.nickname(),
                        user.role()
                ))
                .forEach(userRepository::save);
    }

    private void saveTeams() {
        Map<String, User> usersByEmail = usersByEmail();

        List<DummyTeam> teams = List.of(
                new DummyTeam(
                        "T1 Scrim",
                        "League of Legends",
                        "user1@test.com",
                        List.of("user2@test.com", "user3@test.com", "user4@test.com", "user5@test.com")
                ),
                new DummyTeam(
                        "Spike Rush",
                        "Valorant",
                        "user2@test.com",
                        List.of("user1@test.com", "user3@test.com", "user4@test.com", "admin@test.com")
                ),
                new DummyTeam(
                        "FC Strikers",
                        "FC Online",
                        "user3@test.com",
                        List.of()
                ),
                new DummyTeam(
                        "Ladder Kings",
                        "StarCraft",
                        "user4@test.com",
                        List.of()
                ),
                new DummyTeam(
                        "Lumia Duo",
                        "Eternal Return",
                        "user5@test.com",
                        List.of("user2@test.com")
                ),
                new DummyTeam(
                        "Payload Five",
                        "Overwatch",
                        "admin@test.com",
                        List.of("user1@test.com", "user2@test.com", "user4@test.com", "user5@test.com")
                )
        );

        for (DummyTeam dummyTeam : teams) {
            User captain = usersByEmail.get(dummyTeam.captainEmail());
            Team team = teamRepository.findByName(dummyTeam.name())
                    .orElseGet(() -> teamRepository.save(Team.create(dummyTeam.name(), dummyTeam.game(), captain)));

            saveTeamMember(team, captain, TeamMemberRole.CAPTAIN);
            dummyTeam.memberEmails()
                    .stream()
                    .map(usersByEmail::get)
                    .forEach(user -> saveTeamMember(team, user, TeamMemberRole.MEMBER));
        }
    }

    private void saveTournaments() {
        Map<String, User> usersByEmail = usersByEmail();

        List<DummyTournament> tournaments = List.of(
                new DummyTournament(
                        "롤 5대5 내전 토너먼트",
                        "League of Legends",
                        "오늘 밤 바로 모이는 소환사의 협곡 5대5 팀 대항전입니다.",
                        5,
                        8,
                        1,
                        TournamentStatus.RECRUITING,
                        "user1@test.com"
                ),
                new DummyTournament(
                        "발로란트 주말 컵",
                        "Valorant",
                        "주말 저녁에 진행되는 5인 팀 컵입니다. 팀 합과 브리핑이 승부를 가릅니다.",
                        5,
                        8,
                        2,
                        TournamentStatus.RECRUITING,
                        "user2@test.com"
                ),
                new DummyTournament(
                        "FC 온라인 미니컵",
                        "FC Online",
                        "가볍게 참여할 수 있는 1대1 단판 토너먼트입니다.",
                        1,
                        16,
                        3,
                        TournamentStatus.ONGOING,
                        "user3@test.com"
                ),
                new DummyTournament(
                        "스타크래프트 1대1 토너먼트",
                        "StarCraft",
                        "맵 밴 없이 빠르게 진행하는 1대1 싱글 엘리미네이션입니다.",
                        1,
                        16,
                        4,
                        TournamentStatus.RECRUITING,
                        "user4@test.com"
                ),
                new DummyTournament(
                        "오버워치 팀 배틀",
                        "Overwatch",
                        "거점 장악과 한타 설계가 중요한 5인 팀 배틀입니다.",
                        5,
                        6,
                        -1,
                        TournamentStatus.FINISHED,
                        "user5@test.com"
                ),
                new DummyTournament(
                        "이터널 리턴 듀오 컵",
                        "Eternal Return",
                        "듀오 조합으로 참가하는 저녁 컵 대회입니다.",
                        2,
                        12,
                        5,
                        TournamentStatus.RECRUITING,
                        "admin@test.com"
                )
        );

        tournaments.stream()
                .filter(tournament -> !tournamentRepository.existsByTitle(tournament.title()))
                .map(tournament -> Tournament.create(
                        tournament.title(),
                        tournament.game(),
                        tournament.description(),
                        tournament.teamSize() * tournament.maxTeams(),
                        tournament.teamSize(),
                        tournament.maxTeams(),
                        LocalDateTime.now().plusDays(tournament.startDaysFromNow()),
                        tournament.status(),
                        usersByEmail.get(tournament.creatorEmail())
                ))
                .forEach(tournamentRepository::save);
    }

    private void saveEntries() {
        List<DummyEntry> entries = List.of(
                new DummyEntry("롤 5대5 내전 토너먼트", "T1 Scrim"),
                new DummyEntry("발로란트 주말 컵", "Spike Rush"),
                new DummyEntry("FC 온라인 미니컵", "FC Strikers"),
                new DummyEntry("스타크래프트 1대1 토너먼트", "Ladder Kings"),
                new DummyEntry("오버워치 팀 배틀", "Payload Five"),
                new DummyEntry("이터널 리턴 듀오 컵", "Lumia Duo")
        );

        for (DummyEntry entry : entries) {
            Tournament tournament = tournamentRepository.findByTitle(entry.tournamentTitle()).orElse(null);
            Team team = teamRepository.findByName(entry.teamName()).orElse(null);
            if (tournament == null || team == null || tournamentEntryRepository.existsByTournamentAndTeam(tournament, team)) {
                continue;
            }
            tournamentEntryRepository.save(TournamentEntry.create(tournament, team));
        }
    }

    private void saveTeamMember(Team team, User user, TeamMemberRole role) {
        if (user == null || teamMemberRepository.existsByTeamAndUser(team, user)) {
            return;
        }
        teamMemberRepository.save(TeamMember.create(team, user, role));
    }

    private Map<String, User> usersByEmail() {
        return userRepository.findAll()
                .stream()
                .collect(Collectors.toMap(User::getEmail, user -> user, (left, right) -> left));
    }

    private record DummyUser(
            String email,
            String nickname,
            UserRole role
    ) {
    }

    private record DummyTeam(
            String name,
            String game,
            String captainEmail,
            List<String> memberEmails
    ) {
    }

    private record DummyTournament(
            String title,
            String game,
            String description,
            Integer teamSize,
            Integer maxTeams,
            long startDaysFromNow,
            TournamentStatus status,
            String creatorEmail
    ) {
    }

    private record DummyEntry(
            String tournamentTitle,
            String teamName
    ) {
    }
}
