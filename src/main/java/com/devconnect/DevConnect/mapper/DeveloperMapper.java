package com.devconnect.DevConnect.mapper;

import com.devconnect.DevConnect.dto.DeveloperResponse;
import com.devconnect.DevConnect.model.Developer;
import com.devconnect.DevConnect.model.Skill;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

/** Converts Developer entities to response DTOs. Used only by the service layer. */
@Component
public class DeveloperMapper {

    public DeveloperResponse toResponse(Developer d) {
        List<String> skillNames = new ArrayList<>();
        if (d.getSkills() != null) {
            for (Skill s : d.getSkills()) {
                skillNames.add(s.getName());
            }
        }
        return new DeveloperResponse(
                d.getDeveloperId(),
                d.getName(),
                d.getEmail(),
                d.getPhoneNumber(),
                d.getBio(),
                d.getCity(),
                skillNames,
                d.getLinkedInURL(),
                d.getGithubInURL(),
                d.getYearsOfExperience(),
                d.getCreatedAt(),
                d.getUpdatedAt()
        );
    }

    public List<DeveloperResponse> toResponseList(List<Developer> developers) {
        List<DeveloperResponse> out = new ArrayList<>();
        for (Developer d : developers) {
            out.add(toResponse(d));
        }
        return out;
    }
}
