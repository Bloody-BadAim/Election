package com.election.backendjava.controllers;

import com.election.backendjava.dto.PartyMunicipalityResultDTO;
import com.election.backendjava.models.election.Candidate;
import com.election.backendjava.models.election.Party;
import com.election.backendjava.payload.response.MessageResponse;
import com.election.backendjava.repositories.election.CandidateRepository;
import com.election.backendjava.repositories.election.PartyRepository;
import com.election.backendjava.services.election.ElectionService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api/elections")
@Tag(name = "Election Controller", description = "Manages election-related data such as parties, candidates, and results.")
public class ElectionController {

    private final PartyRepository partyRepository;
    private final CandidateRepository candidateRepository;
    private final ElectionService electionService;

    public ElectionController(PartyRepository partyRepository, CandidateRepository candidateRepository, ElectionService electionService) {
        this.partyRepository = partyRepository;
        this.candidateRepository = candidateRepository;
        this.electionService = electionService;
    }

    @Operation(summary = "Get All Parties", description = "Retrieves a list of all political parties.")
    @ApiResponse(responseCode = "200", description = "List of parties retrieved successfully.")
    @GetMapping("/parties")
    public List<Party> getAllParties() {
        return partyRepository.findAll();
    }

    @Operation(summary = "Get Party by Name", description = "Retrieves details of a political party by its name.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Party details retrieved successfully."),
            @ApiResponse(responseCode = "404", description = "Party not found.")
    })
    @GetMapping("/party/{partyName}")
    public ResponseEntity<?> getParty(
            @Parameter(description = "Name of the political party.", required = true)
            @PathVariable String partyName) {
        Optional<Party> getParty = partyRepository.findByNameIgnoreCase(partyName);

        if (getParty.isPresent()) {
            return ResponseEntity.ok(getParty.get());
        } else {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(new MessageResponse("Party not found with name: " + partyName));
        }
    }

    @Operation(summary = "Get Candidate by Last Name", description = "Retrieves details of a candidate by their last name.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Candidate details retrieved successfully."),
            @ApiResponse(responseCode = "404", description = "Candidate not found.")
    })
    @GetMapping("/candidate/{candidateName}")
    public ResponseEntity<?> getPartyCandidate(
            @Parameter(description = "Last name of the candidate.", required = true)
            @PathVariable String candidateName) {
        Optional<Candidate> getCandidate = candidateRepository.findByLastNameIgnoreCase(candidateName);

        if (getCandidate.isPresent()) {
            return ResponseEntity.ok(getCandidate.get());
        } else {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(new MessageResponse("Candidate not found with name: " + candidateName));
        }
    }

    @Operation(summary = "Get All Candidates", description = "Retrieves a list of all candidates.")
    @ApiResponse(responseCode = "200", description = "List of candidates retrieved successfully.")
    @GetMapping("/candidate")
    public ResponseEntity<List<Candidate>> getAllCandidates() {
        return ResponseEntity.ok(candidateRepository.findAll());
    }

    @Operation(summary = "Get National Results", description = "Retrieves the national election results.")
    @ApiResponse(responseCode = "200", description = "National election results retrieved successfully.")
    @GetMapping("/results")
    public ResponseEntity<List<PartyMunicipalityResultDTO>> getNationalResults() {
        List<PartyMunicipalityResultDTO> results = electionService.getNationalResults();
        return ResponseEntity.ok(results);
    }
}
