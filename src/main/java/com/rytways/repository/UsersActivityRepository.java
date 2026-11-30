package com.rytways.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.rytways.model.UsersActivity;

@Repository
public interface UsersActivityRepository extends JpaRepository<UsersActivity, Long> {
	List<UsersActivity> findByUserId(Long userId);

	void deleteByUserId(Long userId);

	UsersActivity findByUserIdAndActivityId(Long userId, Long activityId);

	@Query("SELECT CASE WHEN COUNT(ua) > 0 THEN true ELSE false END FROM UsersActivity ua WHERE ua.activityId = :activityId AND ua.userId = :userId")
	boolean existsByActivityIdAndUserId(@Param("activityId") Long activityId, @Param("userId") Long userId);
}