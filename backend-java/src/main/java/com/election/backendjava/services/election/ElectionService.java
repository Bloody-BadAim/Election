package com.election.backendjava.services.election;

import com.election.backendjava.dto.PartyMunicipalityResultDTO;
import com.election.backendjava.models.election.ElectionResult;
import com.election.backendjava.repositories.election.ElectionResultRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;

@Service
public class ElectionService {
    private final ElectionResultRepository electionRepository;

    public ElectionService(ElectionResultRepository electionRepository) {
        this.electionRepository = electionRepository;
    }
    public List<PartyMunicipalityResultDTO> getFilteredResults(int year) {
        List<ElectionResult> results = (List<ElectionResult>) electionRepository.findAll();
        return results.stream()
                .filter(result -> result.getElectionYear() == year)
                .map(result -> new PartyMunicipalityResultDTO(
                        result.getMunicipality().getName(),
                        result.getParty().getName(),
                        result.getVotesReceived()))
                .collect(Collectors.toList());
    }

    public List<PartyMunicipalityResultDTO> getNationalResults() {
        return List.of();
    }
}