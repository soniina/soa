package heroes.soap;

import heroes.dto.CarDto;
import heroes.dto.HumanBeingDto;
import heroes.dto.TeamMemberDto;
import heroes.model.TeamMember;
import heroes.service.HumanBeingApiClient;
import heroes.service.HumanBeingServiceException;
import heroes.service.TeamRepository;
import jakarta.jws.WebService;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
@WebService(
        serviceName = "HeroesService",
        portName = "HeroesPort",
        targetNamespace = HeroesSoapService.NAMESPACE,
        endpointInterface = "heroes.soap.HeroesSoapService")
public class HeroesSoapServiceImpl implements HeroesSoapService {
    private static final String LADA = "Красная Lada Kalina";

    private final TeamRepository teamRepository;
    private final HumanBeingApiClient humanBeingApiClient;

    public HeroesSoapServiceImpl(TeamRepository teamRepository, HumanBeingApiClient humanBeingApiClient) {
        this.teamRepository = teamRepository;
        this.humanBeingApiClient = humanBeingApiClient;
    }

    @Override
    public void removeHeroFromTeam(Long teamId, Long heroId) throws HeroesFault {
        requirePositive(teamId, heroId);

        if (!teamRepository.containsMember(teamId, heroId)) {
            if (fetchHero(heroId) == null) {
                throw heroNotFound(heroId);
            }
            throw HeroesFault.of(404, "Герой " + heroId + " не состоит в команде " + teamId);
        }
        teamRepository.removeMember(teamId, heroId);
    }

    @Override
    public List<HumanBeingDto> addCarToTeamHeroesWithoutCar(Long teamId) throws HeroesFault {
        if (teamId == null || teamId < 1) {
            throw HeroesFault.of(400, "Идентификатор команды должен быть больше 0");
        }

        List<HumanBeingDto> updatedHeroes = new ArrayList<>();
        for (TeamMember member : teamRepository.getTeamMembers(teamId)) {
            HumanBeingDto hero = fetchHero(member.getHeroId());
            if (hero == null || hasCar(hero.getCar())) continue;

            if (hero.getCar() == null) {
                hero.setCar(new CarDto(LADA, false));
            } else {
                hero.getCar().setName(LADA);
            }
            try {
                updatedHeroes.add(humanBeingApiClient.updateHero(hero.getId(), hero));
            } catch (HumanBeingServiceException e) {
                throw serviceUnavailable(e);
            }
        }
        return updatedHeroes;
    }

    @Override
    public List<TeamMemberDto> getTeamMembers(Long teamId) throws HeroesFault {
        if (teamId == null || teamId < 1) {
            throw HeroesFault.of(400, "Идентификатор команды должен быть больше 0");
        }
        return toDto(teamRepository.getTeamMembers(teamId));
    }

    @Override
    public List<TeamMemberDto> addHeroToTeam(Long teamId, Long heroId) throws HeroesFault {
        requirePositive(teamId, heroId);
        if (fetchHero(heroId) == null) {
            throw heroNotFound(heroId);
        }
        teamRepository.addMember(teamId, heroId);
        return toDto(teamRepository.getTeamMembers(teamId));
    }

    private HumanBeingDto fetchHero(Long heroId) throws HeroesFault {
        try {
            return humanBeingApiClient.getHeroById(heroId);
        } catch (HumanBeingServiceException e) {
            throw serviceUnavailable(e);
        }
    }

    private static boolean hasCar(CarDto car) {
        return car != null
                && car.getName() != null
                && !car.getName().trim().isEmpty()
                && !car.getName().equalsIgnoreCase("Без машины");
    }

    private static void requirePositive(Long teamId, Long heroId) throws HeroesFault {
        if (teamId == null || teamId < 1 || heroId == null || heroId < 1) {
            throw HeroesFault.of(400, "Идентификаторы должны быть больше 0");
        }
    }

    private static List<TeamMemberDto> toDto(List<TeamMember> members) {
        return members.stream()
                .map(m -> new TeamMemberDto(m.getTeamId(), m.getHeroId()))
                .toList();
    }

    private static HeroesFault heroNotFound(Long heroId) {
        return HeroesFault.of(404, "HumanBeing с идентификатором " + heroId + " не найден");
    }

    private static HeroesFault serviceUnavailable(HumanBeingServiceException e) {
        String message = "Сервис персонажей недоступен: " + e.getMessage();
        return new HeroesFault(message, new HeroesFaultInfo(502, message), e);
    }
}
