package com.jsouza.pmanager.infrastructure.controller;

import com.jsouza.pmanager.domain.applicationservice.ApiKeyService;
import com.jsouza.pmanager.domain.applicationservice.MemberService;
import com.jsouza.pmanager.domain.document.ApiKey;
import com.jsouza.pmanager.domain.entity.Member;
import com.jsouza.pmanager.infrastructure.dto.ApiKeyDTO;
import com.jsouza.pmanager.infrastructure.dto.MemberDTO;
import com.jsouza.pmanager.infrastructure.dto.SaveMemberDataDTO;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.repository.query.Param;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.List;

import static com.jsouza.pmanager.infrastructure.controller.RestConstants.PATH_API_KEYS;
import static com.jsouza.pmanager.infrastructure.controller.RestConstants.PATH_MEMBERS;

@RestController
@RequestMapping(PATH_API_KEYS)
@RequiredArgsConstructor
public class ApiKeyRestResource {

    private final ApiKeyService apiKeyService;

    @PostMapping
    public ResponseEntity<ApiKeyDTO> createApiKey() {
        ApiKey apiKey = apiKeyService.createApiKey();

        return ResponseEntity
                .created(URI.create(PATH_API_KEYS +"/"+ apiKey.getId()))
                .body(ApiKeyDTO.create(apiKey));
    }

    @PutMapping("/{id}/revoke")
    public ResponseEntity<Void> revokeApiKey(@PathVariable("id") String apiKeyId) {
        apiKeyService.RevokeApiKey(apiKeyId);
        return ResponseEntity.noContent().build();
    }
}
