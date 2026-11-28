package heroes.adapter;

import heroes.dto.HumanBeingDto;
import heroes.dto.TeamMemberDto;
import heroes.soap.HeroesFault;
import heroes.soap.HeroesSoapService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@CrossOrigin(origins = "*", allowedHeaders = "*", methods = {
        RequestMethod.GET, RequestMethod.POST, RequestMethod.PUT, RequestMethod.DELETE, RequestMethod.OPTIONS
})
@RestController
@RequestMapping("/heroes")
public class HeroesRestController {
    private final HeroesSoapService soap;

    public HeroesRestController(HeroesSoapService soap) {
        this.soap = soap;
    }

    @DeleteMapping("/team/{team-id}/remove/{hero-id}")
    public ResponseEntity<Void> removeHeroFromTeam(@PathVariable("team-id") Long teamId,
                                                   @PathVariable("hero-id") Long heroId) throws HeroesFault {
        soap.removeHeroFromTeam(teamId, heroId);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/team/{team-id}/car/add")
    public List<HumanBeingDto> addCarToTeamHeroesWithoutCar(@PathVariable("team-id") Long teamId) throws HeroesFault {
        return orEmpty(soap.addCarToTeamHeroesWithoutCar(teamId));
    }

    @GetMapping("/team/{team-id}")
    public List<TeamMemberDto> getTeamMembers(@PathVariable("team-id") Long teamId) throws HeroesFault {
        return orEmpty(soap.getTeamMembers(teamId));
    }

    @PostMapping("/team/{team-id}/add/{hero-id}")
    public List<TeamMemberDto> addHeroToTeam(@PathVariable("team-id") Long teamId,
                                             @PathVariable("hero-id") Long heroId) throws HeroesFault {
        return orEmpty(soap.addHeroToTeam(teamId, heroId));
    }

    /** Пустой список в SOAP-ответе приходит как null. */
    private static <T> List<T> orEmpty(List<T> list) {
        return list == null ? List.of() : list;
    }
}
