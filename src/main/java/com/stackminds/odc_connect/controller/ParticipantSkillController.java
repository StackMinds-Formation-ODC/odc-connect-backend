package com.stackminds.odc_connect.controller;

import com.stackminds.odc_connect.dto.ParticipantSkillRequestDTO;
import com.stackminds.odc_connect.dto.ParticipantSkillResponseDTO;
import com.stackminds.odc_connect.service.ParticipantSkillService;
import jakarta.validation.Valid;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/participant-skills")
@RequiredArgsConstructor
public class ParticipantSkillController {

    private final ParticipantSkillService participantSkillService;

    @PostMapping
    public ResponseEntity<ParticipantSkillResponseDTO> addSkill(@Valid @RequestBody ParticipantSkillRequestDTO requestDTO) {
        return ResponseEntity.status(HttpStatus.CREATED).body(participantSkillService.addSkill(requestDTO));
    }

    @GetMapping
    public ResponseEntity<List<ParticipantSkillResponseDTO>> getSkillsByParticipant(@RequestParam(name = "participantId") Long participantId) {
        return ResponseEntity.ok(participantSkillService.getSkillsByParticipant(participantId));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ParticipantSkillResponseDTO> getParticipantSkillById(@PathVariable Long id) {
        return ResponseEntity.ok(participantSkillService.getParticipantSkillById(id));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ParticipantSkillResponseDTO> updateParticipantSkill(
            @PathVariable Long id,
            @Valid @RequestBody ParticipantSkillRequestDTO requestDTO) {
        return ResponseEntity.ok(participantSkillService.updateParticipantSkill(id, requestDTO));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> removeSkill(@PathVariable Long id) {
        participantSkillService.removeSkill(id);
        return ResponseEntity.noContent().build();
    }
}
