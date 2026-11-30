package com.rytways.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.rytways.model.ActivityMaster;
import com.rytways.model.UsersActivity;
import com.rytways.service.UsersActivityService;

@RestController
@RequestMapping("/usersActivity")
public class UsersActivityController {

    @Autowired
    private UsersActivityService usersActivityService;

    @PostMapping("/create")
    public ResponseEntity<UsersActivity> createUserActivity(@RequestBody UsersActivity usersActivity) {
        try {
            UsersActivity saved = usersActivityService.saveUserActivity(usersActivity);
            return new ResponseEntity<>(saved, HttpStatus.OK);
        } catch (Exception e) {
            e.printStackTrace();
            return new ResponseEntity<>(null, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    @GetMapping("/getAll")
    public ResponseEntity<List<UsersActivity>> getAllUserActivities() {
        try {
            List<UsersActivity> list = usersActivityService.getAllUserActivities();
            return new ResponseEntity<>(list, HttpStatus.OK);
        } catch (Exception e) {
            e.printStackTrace();
            return new ResponseEntity<>(null, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    @GetMapping("/getById/{id}")
    public ResponseEntity<UsersActivity> getUserActivityById(@PathVariable Long id) {
        try {
            UsersActivity activity = usersActivityService.getUserActivityById(id);
            if (activity != null) {
                return new ResponseEntity<>(activity, HttpStatus.OK);
            }
            return new ResponseEntity<>(HttpStatus.NOT_FOUND);
        } catch (Exception e) {
            e.printStackTrace();
            return new ResponseEntity<>(null, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    @GetMapping("/getActivityByUser/{userId}")
    public ResponseEntity<List<ActivityMaster>> getActivitiesByUserId(@PathVariable Long userId) {
        try {
            List<ActivityMaster> list = usersActivityService.getActivitiesByUserId(userId);
            return new ResponseEntity<>(list, HttpStatus.OK);
        } catch (Exception e) {
            e.printStackTrace();
            return new ResponseEntity<>(null, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    @PutMapping("/update/{id}")
    public ResponseEntity<UsersActivity> updateUserActivity(@PathVariable Long id, @RequestBody UsersActivity usersActivity) {
        try {
            UsersActivity updated = usersActivityService.updateUserActivity(id, usersActivity);
            if (updated != null) {
                return new ResponseEntity<>(updated, HttpStatus.OK);
            }
            return new ResponseEntity<>(HttpStatus.NOT_FOUND);
        } catch (Exception e) {
            e.printStackTrace();
            return new ResponseEntity<>(null, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    @DeleteMapping("/delete/{userId}/{activityId}")
    public ResponseEntity<String> deleteUserActivity(@PathVariable Long userId, @PathVariable Long activityId) {
        try {
            String res = usersActivityService.deleteUserActivity(userId, activityId);
            return new ResponseEntity<>("Deleted successfully", HttpStatus.OK);
        } catch (Exception e) {
            e.printStackTrace();
            return new ResponseEntity<>("Failed to delete", HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }
}