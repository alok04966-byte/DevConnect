package com.devconnect.DevConnect.service.Impl;

import com.devconnect.DevConnect.dto.developer.CreateDeveloperRequestDTO;
import com.devconnect.DevConnect.dto.developer.DeveloperResponseDTO;
import com.devconnect.DevConnect.dto.developer.PatchDeveloperRequestDTO;
import com.devconnect.DevConnect.dto.developer.UpdateDeveloperRequestDTO;
import com.devconnect.DevConnect.exception.BadRequestException;
import com.devconnect.DevConnect.exception.DuplicateResourceException;
import com.devconnect.DevConnect.exception.ResourceNotFoundException;
import com.devconnect.DevConnect.model.Developer;
import com.devconnect.DevConnect.repository.DeveloperRepository;
import com.devconnect.DevConnect.service.DeveloperService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class DeveloperServiceImpl implements DeveloperService {

    private final DeveloperRepository developerRepository;
    private final SkillResolutionHelper skillResolutionHelper;

    public DeveloperServiceImpl(
            DeveloperRepository developerRepository,
            SkillResolutionHelper skillResolutionHelper) {
        this.developerRepository = developerRepository;
        this.skillResolutionHelper = skillResolutionHelper;
    }

    @Override
    @Transactional(readOnly = true)
    public List<DeveloperResponseDTO> getAllDevelopers() {
        return developerRepository.findAll()
                .stream()
                .map(DeveloperResponseDTO::from)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public DeveloperResponseDTO getDeveloperById(Long developerId) {
        Developer developer = findDeveloperOrThrow(developerId);
        return DeveloperResponseDTO.from(developer);
    }

    @Override
    @Transactional(readOnly = true)
    public List<DeveloperResponseDTO> getDevelopersBySkill(String skill) {
        if (skill == null || skill.isBlank()) {
            throw new BadRequestException("Skill query parameter must not be blank");
        }
        return developerRepository.getDeveloperBySkill(skill.trim())
                .stream()
                .map(DeveloperResponseDTO::from)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional
    public DeveloperResponseDTO createDeveloper(CreateDeveloperRequestDTO dto) {
        String email = dto.getEmail().trim();
        String phone = dto.getPhoneNumber().trim();

        if (developerRepository.existsByEmailOrPhoneNumber(email, phone)) {
            throw new DuplicateResourceException(
                    "A developer with this email or phone number already exists"
            );
        }

        Developer newDeveloper = new Developer();
        newDeveloper.setName(dto.getName().trim());
        newDeveloper.setEmail(email);
        newDeveloper.setPhoneNumber(phone);
        newDeveloper.setBio(dto.getBio().trim());
        newDeveloper.setLinkedInURL(trimToNull(dto.getLinkedInUrl()));
        newDeveloper.setGitHubURL(trimToNull(dto.getGithubUrl()));
        newDeveloper.setYearsOfExperience(dto.getYearsOfExperience());
        newDeveloper.setSkills(skillResolutionHelper.resolveSkills(dto.getSkillIds()));

        Developer savedDeveloper = developerRepository.saveAndFlush(newDeveloper);
        return DeveloperResponseDTO.from(savedDeveloper);
    }

    @Override
    @Transactional
    public DeveloperResponseDTO replaceDeveloper(Long developerId, UpdateDeveloperRequestDTO dto) {
        Developer existing = findDeveloperOrThrow(developerId);
        String email = dto.getEmail().trim();
        String phone = dto.getPhoneNumber().trim();

        validateUniquenessForUpdate(developerId, email, phone);

        existing.setName(dto.getName().trim());
        existing.setEmail(email);
        existing.setPhoneNumber(phone);
        existing.setBio(dto.getBio().trim());
        existing.setLinkedInURL(trimToNull(dto.getLinkedInUrl()));
        existing.setGitHubURL(trimToNull(dto.getGithubUrl()));
        existing.setYearsOfExperience(dto.getYearsOfExperience());
        existing.setSkills(skillResolutionHelper.resolveSkills(dto.getSkillIds()));

        Developer saved = developerRepository.saveAndFlush(existing);
        return DeveloperResponseDTO.from(saved);
    }

    @Override
    @Transactional
    public DeveloperResponseDTO updateDeveloper(Long developerId, PatchDeveloperRequestDTO dto) {
        Developer existing = findDeveloperOrThrow(developerId);

        if (dto.isNamePresent()) {
            existing.setName(requireNonBlank(dto.getName(), "name"));
        }
        if (dto.isEmailPresent()) {
            String email = requireNonBlank(dto.getEmail(), "email");
            if (developerRepository.existsByEmailAndDeveloperIdNot(email, developerId)) {
                throw new DuplicateResourceException("A developer with email '" + email + "' already exists");
            }
            existing.setEmail(email);
        }
        if (dto.isPhoneNumberPresent()) {
            String phone = requireNonBlank(dto.getPhoneNumber(), "phoneNumber");
            if (developerRepository.existsByPhoneNumberAndDeveloperIdNot(phone, developerId)) {
                throw new DuplicateResourceException("A developer with phoneNumber '" + phone + "' already exists");
            }
            existing.setPhoneNumber(phone);
        }
        if (dto.isBioPresent()) {
            existing.setBio(requireNonBlank(dto.getBio(), "bio"));
        }
        if (dto.isGithubUrlPresent()) {
            existing.setGitHubURL(trimToNull(dto.getGithubUrl()));
        }
        if (dto.isLinkedInUrlPresent()) {
            existing.setLinkedInURL(trimToNull(dto.getLinkedInUrl()));
        }
        if (dto.isYearsOfExperiencePresent()) {
            Double yoe = dto.getYearsOfExperience();
            if (yoe == null || yoe < 0 || yoe > 60) {
                throw new BadRequestException("yearsOfExperience must be between 0 and 60 and cannot be null");
            }
            existing.setYearsOfExperience(yoe);
        }
        if (dto.isSkillIdsPresent()) {
            existing.setSkills(skillResolutionHelper.resolveSkills(dto.getSkillIds()));
        }

        Developer saved = developerRepository.saveAndFlush(existing);
        return DeveloperResponseDTO.from(saved);
    }

    private Developer findDeveloperOrThrow(Long developerId) {
        return developerRepository.findById(developerId)
                .orElseThrow(() -> new ResourceNotFoundException("Developer", "id", developerId));
    }

    private void validateUniquenessForUpdate(Long developerId, String email, String phone) {
        if (developerRepository.existsByEmailAndDeveloperIdNot(email, developerId)) {
            throw new DuplicateResourceException("A developer with email '" + email + "' already exists");
        }
        if (developerRepository.existsByPhoneNumberAndDeveloperIdNot(phone, developerId)) {
            throw new DuplicateResourceException("A developer with phoneNumber '" + phone + "' already exists");
        }
    }

    private static String requireNonBlank(String value, String fieldName) {
        if (value == null || value.isBlank()) {
            throw new BadRequestException(fieldName + " must not be null or blank");
        }
        return value.trim();
    }

    private static String trimToNull(String value) {
        if (value == null) {
            return null;
        }
        String trimmed = value.trim();
        return trimmed.isEmpty() ? null : trimmed;
    }
}
