package com.rytways.service;

import java.util.ArrayList;
import java.util.List;

import javax.transaction.Transactional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.rytways.model.ActivityMaster;
import com.rytways.model.UsersActivity;
import com.rytways.repository.ActivityMasterRepo;
import com.rytways.repository.UsersActivityRepository;

@Service
public class UsersActivityService {

	@Autowired
	private UsersActivityRepository usersActivityRepository;
	@Autowired
    private ActivityMasterRepo activityMasterRepository;

	@Transactional
	public List<ActivityMaster> getActivitiesByUserId(Long userId) {
		List<UsersActivity> userActivities = usersActivityRepository.findByUserId(userId);
		List<ActivityMaster> activityMasters = new ArrayList<>();
		for (UsersActivity ua : userActivities) {
			if (ua.getActivityMasters() != null) {
				activityMasters.add(ua.getActivityMasters());
			}
		}
		return activityMasters;
	}

	public UsersActivity saveUserActivity(UsersActivity usersActivity) {
		UsersActivity saved = usersActivityRepository.save(usersActivity);
		if (saved.getActivityId() != null) {
			ActivityMaster master = activityMasterRepository.findById(saved.getActivityId()).orElse(null);
			saved.setActivityMasters(master);
		}
		return saved;
	}

	public List<UsersActivity> getAllUserActivities() {
		return usersActivityRepository.findAll();
	}

	public UsersActivity getUserActivityById(Long id) {
		return usersActivityRepository.findById(id).orElse(null);
	}

	public UsersActivity updateUserActivity(Long id, UsersActivity updatedActivity) {
		if (usersActivityRepository.existsById(id)) {
			updatedActivity.setUsersActvityId(id);
			return usersActivityRepository.save(updatedActivity);
		}
		return null;
	}

	public String deleteUserActivity(Long userId, Long activityId) {
		UsersActivity usersActivity = usersActivityRepository.findByUserIdAndActivityId(userId, activityId);
		try {
			usersActivityRepository.deleteById(usersActivity.getUsersActvityId());
			return "";
		} catch (Exception e) {
			return e.getMessage();
		}

	}
}