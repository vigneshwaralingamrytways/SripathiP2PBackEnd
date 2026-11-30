package com.rytways.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.rytways.model.IssueSolutionComments;

@Repository
public interface IssueSolutionCommentsRepo
		extends JpaRepository<IssueSolutionComments, Long>, JpaSpecificationExecutor<IssueSolutionComments> {

	List<IssueSolutionComments> findByIssueId(Long issueId);

	@Query("SELECT isc, p.processName, f.functionName, a.activityName " + "FROM IssueSolutionComments isc "
			+ "JOIN IssueSolution isol ON isc.issueId = isol.issueId "
			+ "JOIN ActivityMaster a ON isol.functionActivityId = a.activityId "
			+ "JOIN FunctionMaster f ON a.functionId = f.functionId "
			+ "JOIN ProcessMaster p ON f.processId = p.processId "
			+ "WHERE (:processId IS NULL OR p.processId = :processId) "
			+ "AND (:functionId IS NULL OR f.functionId = :functionId) "
			+ "AND (:activityId IS NULL OR a.activityId = :activityId) "
			+ "AND (:commentStatus IS NULL OR :commentStatus = '' OR isc.commentStatus = :commentStatus)")
	List<Object[]> findIssueSolutionComments(@Param("processId") Long processId, @Param("functionId") Long functionId,
			@Param("activityId") Long activityId, @Param("commentStatus") String commentStatus);

}
