package com.rytways.service;

import java.util.List;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.rytways.dto.LoadOptionsDto;
import com.rytways.model.ComplaintWorkFlowDetail;
import com.rytways.repository.ComplaintWorkFlowDetailRepo;
import com.rytways.repository.RoleRepository;
import com.rytways.repository.UserRepository;

@Service
public class WorkFlowConfigService {

    @Autowired
    private ComplaintWorkFlowDetailRepo complaintWorkFlowDetailRepo;

    @Autowired
    private UserRepository userRepo;

    @Autowired
    private RoleRepository roleRepo;

    @Transactional
    public ComplaintWorkFlowDetail saveWorkflowDetail(ComplaintWorkFlowDetail entity) {
        if (entity.getId() != null && entity.getId() > 0) {
            ComplaintWorkFlowDetail existing = complaintWorkFlowDetailRepo.findById(entity.getId())
                    .orElseThrow(() -> new IllegalArgumentException("Workflow not found"));
            entity.setCreatedBy(existing.getCreatedBy());
            entity.setCreatedOn(existing.getCreatedOn());
        }
        return complaintWorkFlowDetailRepo.save(entity);
    }

    public List<ComplaintWorkFlowDetail> listWorkflowDetails() {
        return complaintWorkFlowDetailRepo.findAll();
    }

    public void deleteWorkflowDetail(Long id) {
        if (!complaintWorkFlowDetailRepo.existsById(id)) {
            throw new IllegalArgumentException("Workflow not found");
        }
        complaintWorkFlowDetailRepo.deleteById(id);
    }

    public List<LoadOptionsDto> loadUserOptions() {
        return userRepo.findAll().stream()
                .filter(u -> "Internal".equalsIgnoreCase(u.getUserType()))
                .map(u -> new LoadOptionsDto(Long.valueOf(u.getUserId()), u.getUserName()))
                .collect(Collectors.toList());
    }

    public List<LoadOptionsDto> loadRoleOptions() {
        return roleRepo.findAll().stream()
                .map(r -> new LoadOptionsDto(Long.valueOf(r.getRoleId()), r.getRoleName()))
                .collect(Collectors.toList());
    }
}