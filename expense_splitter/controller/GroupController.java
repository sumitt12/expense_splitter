package com.sumit.expense_splitter.controller;

import com.sumit.expense_splitter.dto.*;
import com.sumit.expense_splitter.service.GroupService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;
import java.util.List;

@RestController
@RequestMapping("/api")
public class GroupController {

    private final GroupService groupService;

    public GroupController(GroupService groupService) {
        this.groupService = groupService;
    }

    @PostMapping("/groups")
    public ResponseEntity<GroupResponse> createGroup(@RequestBody CreateGroupRequest req, Principal principal) {
        String creatorEmail = principal.getName(); // email as username
        var resp = groupService.createGroup(req, creatorEmail);
        return ResponseEntity.ok(resp);
    }

    @PostMapping("/groups/{groupId}/members")
    public ResponseEntity<GroupMemberResponse> addMember(@PathVariable Long groupId, @RequestBody AddMemberRequest req, Principal principal) {
        String actedBy = principal.getName();
        var resp = groupService.addMember(groupId, req.getUserId(), actedBy);
        return ResponseEntity.ok(resp);
    }

    @GetMapping("/users/{userId}/groups")
    public ResponseEntity<List<GroupResponse>> getGroupsForUser(@PathVariable Long userId) {
        var list = groupService.getGroupsOfUser(userId);
        return ResponseEntity.ok(list);
    }
}