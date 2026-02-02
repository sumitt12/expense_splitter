package com.sumit.expense_splitter.service;

import com.sumit.expense_splitter.dto.*;
import com.sumit.expense_splitter.entity.*;
import com.sumit.expense_splitter.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class GroupService {

    private final GroupRepository groupRepository;
    private final GroupMemberRepository groupMemberRepository;
    private final UserRepository userRepository;
    private final AuditLogService auditLogService;

    public GroupService(
            GroupRepository groupRepository,
            GroupMemberRepository groupMemberRepository,
            UserRepository userRepository,
            AuditLogService auditLogService
    ) {
        this.groupRepository = groupRepository;
        this.groupMemberRepository = groupMemberRepository;
        this.userRepository = userRepository;
        this.auditLogService = auditLogService;
    }

    @Transactional
    public GroupResponse createGroup(CreateGroupRequest req, String creatorEmail) {

        User creator = userRepository.findByEmail(creatorEmail)
                .orElseThrow(() -> new IllegalArgumentException("Creator not found"));

        Group group = new Group();
        group.setName(req.getName());
        group.setDescription(req.getDescription());
        group.setCreatedBy(creator);

        Group saved = groupRepository.save(group);

        GroupMember gm = new GroupMember();
        gm.setGroup(saved);
        gm.setUser(creator);
        gm.setRole(GroupMember.Role.ADMIN);
        groupMemberRepository.save(gm);

        // 🔍 AUDIT LOG
        auditLogService.logAction(
                creator.getId(),
                "GROUP_CREATED",
                "Group '" + saved.getName() + "' created"
        );

        GroupResponse resp = new GroupResponse();
        resp.setId(saved.getId());
        resp.setName(saved.getName());
        resp.setDescription(saved.getDescription());
        resp.setCreatedBy(creator.getEmail());

        return resp;
    }

    @Transactional
    public GroupMemberResponse addMember(Long groupId, Long userId, String actionByEmail) {

        Group group = groupRepository.findById(groupId)
                .orElseThrow(() -> new IllegalArgumentException("Group not found"));

        User actionBy = userRepository.findByEmail(actionByEmail)
                .orElseThrow(() -> new IllegalArgumentException("Actor not found"));

        User userToAdd = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("User to add not found"));

        if (groupMemberRepository.findByGroupIdAndUserId(groupId, userId).isPresent()) {
            throw new IllegalArgumentException("User already member");
        }

        GroupMember gm = new GroupMember();
        gm.setGroup(group);
        gm.setUser(userToAdd);
        gm.setRole(GroupMember.Role.MEMBER);
        groupMemberRepository.save(gm);

        //AUDIT LOG
        auditLogService.logAction(
                actionBy.getId(),
                "GROUP_MEMBER_ADDED",
                "User " + userToAdd.getEmail() +
                        " added to group '" + group.getName() + "'"
        );

        GroupMemberResponse res = new GroupMemberResponse();
        res.setGroupId(groupId);
        res.setUserId(userId);
        res.setStatus("ADDED");

        return res;
    }

    @Transactional(readOnly = true)
    public List<GroupResponse> getGroupsOfUser(Long userId) {

        List<GroupMember> members = groupMemberRepository.findByUserId(userId);

        return members.stream()
                .map(m -> {
                    Group g = m.getGroup();
                    GroupResponse r = new GroupResponse();
                    r.setId(g.getId());
                    r.setName(g.getName());
                    r.setDescription(g.getDescription());
                    r.setCreatedBy(
                            g.getCreatedBy() != null
                                    ? g.getCreatedBy().getEmail()
                                    : null
                    );
                    return r;
                })
                .collect(Collectors.toList());
    }
}
