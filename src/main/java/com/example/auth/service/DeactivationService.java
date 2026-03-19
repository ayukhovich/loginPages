package com.example.auth.service;

import com.example.auth.dto.DeactivationRequest;
import com.example.auth.dto.UserDeactivationDto;
import com.example.auth.entity.User;
import com.example.auth.entity.UserDeactivation;
import com.example.auth.repository.UserDeactivationRepository;
import com.example.auth.repository.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class DeactivationService {

    private static final Logger logger = LoggerFactory.getLogger(DeactivationService.class);

    @Autowired
    private UserDeactivationRepository deactivationRepository;

    @Autowired
    private  UserRepository userRepository;

    @Transactional
    public UserDeactivationDto deactivateUser(DeactivationRequest request, String deactivatedBy) {
        if ("admin".equalsIgnoreCase(request.getUserId())) {
            throw new IllegalArgumentException("Cannot deactivate admin user");
        }
        
        User user = userRepository.findByUserId(request.getUserId())
                .orElseThrow(() -> new IllegalArgumentException("User not found: " + request.getUserId()));
        User deactivator = userRepository.findByUserId(deactivatedBy)
                .orElseThrow(() -> new IllegalArgumentException("Deactivator not found: " + deactivatedBy));
        
        UserDeactivation deactivation = new UserDeactivation();
        deactivation.setUser(user);
        deactivation.setDeactivatedAt(request.getDeactivatedAt() != null ? request.getDeactivatedAt() : LocalDateTime.now());
        deactivation.setReactivatesAt(request.getReactivatesAt());
        deactivation.setReason(request.getReason());
        deactivation.setDeactivatedByUser(deactivator);
        
        UserDeactivation saved = deactivationRepository.save(deactivation);
        
        logger.info("User {} deactivated by {} until {}", request.getUserId(), deactivatedBy, 
                request.getReactivatesAt() != null ? request.getReactivatesAt() : "indefinite");
        
        return toDto(saved);
    }

    @Transactional
    public void reactivateUser(String userId) {
        deactivationRepository.findLatestByUserId(userId).ifPresent(deactivation -> {
            deactivation.setReactivatesAt(LocalDateTime.now().minusMinutes(1));
            deactivationRepository.save(deactivation);
            logger.info("User {} reactivated manually", userId);
        });
    }

    @Transactional
    public void reactivateUserFully(String userId) {
        deactivationRepository.deleteByUserId(userId);
        logger.info("All deactivation records deleted for user {}", userId);
    }

    @Transactional
    public void deleteDeactivation(Long deactivationId) {
        deactivationRepository.deleteById(deactivationId);
    }

    public boolean isUserDeactivated(String userId) {
        List<UserDeactivation> deactivations = deactivationRepository.findByUserIdOrderByDeactivatedAtDesc(userId);
        LocalDateTime now = LocalDateTime.now();
        
        for (UserDeactivation deactivation : deactivations) {
            if (deactivation.isCurrentlyDeactivatedAt(now)) {
                return true;
            }
        }
        return false;
    }

    public Optional<UserDeactivationDto> getActiveDeactivation(String userId) {
        List<UserDeactivation> deactivations = deactivationRepository.findByUserIdOrderByDeactivatedAtDesc(userId);
        LocalDateTime now = LocalDateTime.now();
        
        return deactivations.stream()
                .filter(d -> d.isCurrentlyDeactivatedAt(now))
                .findFirst()
                .map(this::toDto);
    }

    public Optional<UserDeactivationDto> getUserDeactivationStatus(String userId) {
        return getActiveDeactivation(userId);
    }

    public List<UserDeactivationDto> getAllDeactivations() {
        return deactivationRepository.findAll()
                .stream()
                .map(this::toDto)
                .collect(Collectors.toList());
    }

    public List<UserDeactivationDto> getUserDeactivations(String userId) {
        return deactivationRepository.findByUserIdOrderByDeactivatedAtDesc(userId)
                .stream()
                .map(this::toDto)
                .collect(Collectors.toList());
    }

    public String getDeactivationMessage(String userId) {
        Optional<UserDeactivationDto> deactivation = getActiveDeactivation(userId);
        if (deactivation.isEmpty()) {
            return "Account deactivated";
        }
        
        StringBuilder message = new StringBuilder();
        if (deactivation.get().getReason() != null && !deactivation.get().getReason().isEmpty()) {
            message.append("Reason: ").append(deactivation.get().getReason());
        }
        if (deactivation.get().isIndefinite()) {
            if (message.length() > 0) message.append(". ");
            message.append("This deactivation is indefinite.");
        } else {
            if (message.length() > 0) message.append(". ");
            message.append("Time remaining: ").append(deactivation.get().getTimeRemaining());
        }
        return message.toString();
    }

    private UserDeactivationDto toDto(UserDeactivation deactivation) {
        return new UserDeactivationDto(
                deactivation.getId(),
                deactivation.getUser().getUserId(),
                deactivation.getDeactivatedAt(),
                deactivation.getReactivatesAt(),
                deactivation.getReason(),
                deactivation.getDeactivatedByUser() != null ? deactivation.getDeactivatedByUser().getUserId() : null,
                deactivation.isCurrentlyDeactivated()
        );
    }
}
