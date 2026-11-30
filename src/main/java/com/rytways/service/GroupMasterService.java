package com.rytways.service;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;

import com.rytways.model.GroupMaster;
import com.rytways.repository.GroupMasterRepository;
import com.rytways.specifications.GroupMasterSpec;

@Service
public class GroupMasterService {

    @Autowired
    private GroupMasterRepository groupMasterRepository;
 

    public List<GroupMaster> getAll() {
        return groupMasterRepository.findAll();
    }

    public List<GroupMaster> search(GroupMaster filter) {
        Specification<GroupMaster> spec =
                Specification.where(GroupMasterSpec.groupNameLike(filter.getGroupName()))
                             .and(GroupMasterSpec.loadForActiveEquals(filter.getActive()));
        return groupMasterRepository.findAll(spec);
    }


    public GroupMaster getById(Long id) {
        return groupMasterRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("GroupMaster not found with id: " + id));
    }
 

    public GroupMaster create(GroupMaster groupMaster) {
        if (groupMaster.getGroupName() == null || groupMaster.getGroupName().trim().isEmpty()) {
            throw new RuntimeException("Group Name is required");
        }
        if (!groupMasterRepository.findByGroupNameIgnoreCase(groupMaster.getGroupName().trim()).isEmpty()) {
            throw new RuntimeException("Group Name already exists");
        }
        if (groupMaster.getActive() == null) {
            groupMaster.setActive(true);
        }
        groupMaster.setGroupName(groupMaster.getGroupName().trim());
        return groupMasterRepository.save(groupMaster);
    }
 

    public GroupMaster update(Long id, GroupMaster groupMaster) {
        GroupMaster existing = getById(id);

        if (groupMaster.getGroupName() == null || groupMaster.getGroupName().trim().isEmpty()) {
            throw new RuntimeException("Group Name is required");
        }

        List<GroupMaster> sameName =
                groupMasterRepository.findByGroupNameIgnoreCase(groupMaster.getGroupName().trim());
        if (!sameName.isEmpty() && sameName.get(0).getGroupId() != id) {
            throw new RuntimeException("Group Name already exists");
        }

        existing.setGroupName(groupMaster.getGroupName().trim());
        if (groupMaster.getActive() != null) {
            existing.setActive(groupMaster.getActive());
        }
        return groupMasterRepository.save(existing);
    }
 

    public void delete(Long id) {
        GroupMaster existing = getById(id);
        existing.setActive(false);
        groupMasterRepository.save(existing);
    }
}