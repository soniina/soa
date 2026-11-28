package heroes.dto;

public class TeamMemberDto {
    private Long teamId;
    private Long heroId;

    public TeamMemberDto() {}

    public TeamMemberDto(Long teamId, Long heroId) {
        this.teamId = teamId;
        this.heroId = heroId;
    }

    public Long getTeamId() { return teamId; }
    public void setTeamId(Long teamId) { this.teamId = teamId; }

    public Long getHeroId() { return heroId; }
    public void setHeroId(Long heroId) { this.heroId = heroId; }
}
