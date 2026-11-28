package heroes.soap;

import heroes.dto.HumanBeingDto;
import heroes.dto.TeamMemberDto;
import jakarta.jws.WebMethod;
import jakarta.jws.WebParam;
import jakarta.jws.WebResult;
import jakarta.jws.WebService;

import java.util.List;

@WebService(name = "HeroesPortType", targetNamespace = HeroesSoapService.NAMESPACE)
public interface HeroesSoapService {
    String NAMESPACE = "http://soa.ifmo.ru/heroes";

    /** Удалить героя из команды (бывший DELETE /heroes/team/{team-id}/remove/{hero-id}). */
    @WebMethod(operationName = "removeHeroFromTeam")
    void removeHeroFromTeam(@WebParam(name = "teamId") Long teamId,
                            @WebParam(name = "heroId") Long heroId) throws HeroesFault;

    /** Пересадить героев команды без машины на красные Lada Kalina (бывший POST /heroes/team/{team-id}/car/add). */
    @WebMethod(operationName = "addCarToTeamHeroesWithoutCar")
    @WebResult(name = "hero")
    List<HumanBeingDto> addCarToTeamHeroesWithoutCar(@WebParam(name = "teamId") Long teamId) throws HeroesFault;

    /** Состав команды (бывший GET /heroes/team/{team-id}). */
    @WebMethod(operationName = "getTeamMembers")
    @WebResult(name = "member")
    List<TeamMemberDto> getTeamMembers(@WebParam(name = "teamId") Long teamId) throws HeroesFault;

    /** Добавить героя в команду (бывший POST /heroes/team/{team-id}/add/{hero-id}). */
    @WebMethod(operationName = "addHeroToTeam")
    @WebResult(name = "member")
    List<TeamMemberDto> addHeroToTeam(@WebParam(name = "teamId") Long teamId,
                                      @WebParam(name = "heroId") Long heroId) throws HeroesFault;
}
