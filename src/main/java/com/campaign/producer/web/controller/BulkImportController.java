package com.campaign.producer.web.controller;

import com.campaign.producer.model.*;
import com.campaign.producer.repository.ActivityRepository;
import com.campaign.producer.repository.ProgramRepository;
import com.campaign.producer.repository.SubCampaignRepository;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import org.springframework.http.HttpStatus;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.*;

@RestController
@RequestMapping("/create/programs/bulk")
public class BulkImportController {

    private final ProgramRepository programRepository;
    private final SubCampaignRepository subCampaignRepository;
    private final ActivityRepository activityRepository;

    public BulkImportController(ProgramRepository programRepository,
            SubCampaignRepository subCampaignRepository,
            ActivityRepository activityRepository) {
        this.programRepository = programRepository;
        this.subCampaignRepository = subCampaignRepository;
        this.activityRepository = activityRepository;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Transactional
    public Map<String, Object> importAll(@RequestBody RootRequest request) {
        if (request == null || request.programs == null || request.programs.isEmpty()) {
            return Map.of("createdPrograms", 0, "createdCampaigns", 0, "createdSubCampaigns", 0, "createdActivities",
                    0);
        }

        int programCount = 0;
        int campaignCount = 0;
        int subCampaignCount = 0;
        int activityCount = 0;
        List<UUID> programIds = new ArrayList<>();

        for (ProgramDTO pDto : request.programs) {
            Program program = new Program();
            program.setName(pDto.name);
            program.setDescription(pDto.description);
            if (pDto.status != null)
                program.setStatus(pDto.status);
            program.setStartDate(pDto.startDate);
            program.setEndDate(pDto.endDate);
            program.setCampaigns(new ArrayList<>());

            if (pDto.campaigns != null) {
                for (CampaignDTO cDto : pDto.campaigns) {
                    Campaign campaign = new Campaign();
                    campaign.setProgram(program);
                    campaign.setName(cDto.name);
                    campaign.setObjective(cDto.objective);
                    if (cDto.status != null)
                        campaign.setStatus(cDto.status);
                    campaign.setStartDate(cDto.startDate);
                    campaign.setEndDate(cDto.endDate);
                    campaign.setBudget(cDto.budget);

                    program.getCampaigns().add(campaign);
                    campaignCount++;
                }
            }

            // Save program with cascaded campaigns
            program = programRepository.save(program);
            programIds.add(program.getId());
            programCount++;

            // For each campaign, create sub-campaigns and activities
            if (pDto.campaigns != null) {
                for (int i = 0; i < pDto.campaigns.size(); i++) {
                    CampaignDTO cDto = pDto.campaigns.get(i);
                    // The saved campaign is in the same order as added to program.getCampaigns()
                    Campaign campaign = program.getCampaigns().get(i);

                    if (cDto.subCampaigns != null) {
                        List<SubCampaign> subsToSave = new ArrayList<>();
                        List<Activity> actsToSave = new ArrayList<>();

                        for (SubCampaignDTO sDto : cDto.subCampaigns) {
                            SubCampaign sub = new SubCampaign();
                            sub.setCampaign(campaign);
                            sub.setName(sDto.name);
                            sub.setSegment(sDto.segment);
                            if (sDto.status != null)
                                sub.setStatus(sDto.status);
                            sub.setStartDate(sDto.startDate);
                            sub.setEndDate(sDto.endDate);

                            subsToSave.add(sub);

                            if (sDto.activities != null) {
                                for (ActivityDTO aDto : sDto.activities) {
                                    Activity a = new Activity();
                                    a.setSubCampaign(sub);
                                    a.setName(aDto.name);
                                    if (aDto.type != null)
                                        a.setType(aDto.type);
                                    if (aDto.status != null)
                                        a.setStatus(aDto.status);
                                    a.setScheduledAt(aDto.scheduledAt);
                                    // aDto.channelRef and aDto.attributes are intentionally ignored
                                    actsToSave.add(a);
                                    activityCount++;
                                }
                            }
                            subCampaignCount++;
                        }

                        // Persist sub-campaigns first to get IDs, then activities
                        subCampaignRepository.saveAll(subsToSave);
                        activityRepository.saveAll(actsToSave);
                    }
                }
            }
        }

        Map<String, Object> result = new LinkedHashMap<>();
        result.put("createdPrograms", programCount);
        result.put("createdCampaigns", campaignCount);
        result.put("createdSubCampaigns", subCampaignCount);
        result.put("createdActivities", activityCount);
        result.put("programIds", programIds);
        return result;
    }

    // DTOs matching expected JSON payload. We ignore unknown fields safely.
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class RootRequest {
        public List<ProgramDTO> programs;
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class ProgramDTO {
        public String name;
        public String description;
        public Status status;
        public LocalDate startDate;
        public LocalDate endDate;
        public List<CampaignDTO> campaigns;
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class CampaignDTO {
        public String name;
        public String objective;
        public Status status;
        public LocalDate startDate;
        public LocalDate endDate;
        public BigDecimal budget;
        public List<SubCampaignDTO> subCampaigns;
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class SubCampaignDTO {
        public String name;
        public String segment;
        public Status status;
        public LocalDate startDate;
        public LocalDate endDate;
        public List<ActivityDTO> activities;
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class ActivityDTO {
        public String name;
        public ActivityType type;
        public ActivityStatus status;
        public Instant scheduledAt;
        // extras in payload
        public String channelRef;
        public Map<String, String> attributes;
    }
}
