package com.sinha.AiExtension.Controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.sinha.AiExtension.Model.ResearchRequest;
import com.sinha.AiExtension.Service.ResearchService;

import java.util.Map;

@RestController
@CrossOrigin(origins = "*")
@RequestMapping("/api/research")
public class ResearchController {

    @Autowired
    private ResearchService researchService;

    @PostMapping("/process")
    public ResponseEntity<String> processContent(@RequestBody ResearchRequest request) {
        try {
            // Get the processed result
            String result = researchService.processContent(request);

            // Return the result as a JSON object
            return ResponseEntity.ok().body(result);
        } catch (Exception e) {
            // Return an error response if something goes wrong
            return ResponseEntity.status(500).body("Not found");
        }
    }
}