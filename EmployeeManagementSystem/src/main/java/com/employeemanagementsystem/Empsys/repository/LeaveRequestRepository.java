package com.employeemanagementsystem.Empsys.repository;

import static org.springframework.test.web.client.match.MockRestRequestMatchers.queryParam;

import java.sql.PreparedStatement;
import java.sql.Statement;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;

import com.employeemanagementsystem.Empsys.RowMapper.LeaveRequestRowMapper;
import com.employeemanagementsystem.Empsys.entities.LeaveRequest;
import com.employeemanagementsystem.Empsys.enums.LeaveStatus;


@Repository
public class LeaveRequestRepository {
	
	@Autowired
	private  JdbcTemplate jdbcTemplate;
	
	@Autowired
	private  LeaveRequestRowMapper leaveRequestRowMapper;
	
	//custom query to add leave request
	public LeaveRequest addLeaveRequest (LeaveRequest leaveRequest) {
		String sql = """
				INSERT INTO leave_requests 
				(
				leave_type, 
				start_date, 
				end_date, 
				reason, 
				status, 
				manager_comments, 
				employee_id
				)
				VALUES (?, ?, ?, ?, ?, ?, ?)
				""";
              
		KeyHolder keyHolder = new GeneratedKeyHolder();
		jdbcTemplate.update(connection -> {
			PreparedStatement ps = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
			ps.setString(1, leaveRequest.getLeaveType());
			ps.setDate(2, java.sql.Date.valueOf(leaveRequest.getStartDate()));
			ps.setDate(3, java.sql.Date.valueOf(leaveRequest.getEndDate()));
			ps.setString(4, leaveRequest.getReason());
			ps.setString(5, leaveRequest.getStatus().name());
			ps.setString(6, leaveRequest.getManagerComments());
			ps.setLong(7, leaveRequest.getEmployee().getEmployeeId());
			return ps;
		}, keyHolder);
		
		Number generatedId = keyHolder.getKey();
		if (generatedId != null) {
			leaveRequest.setLeaveId(generatedId.longValue());
		}
		return leaveRequest;
	}
	
	//get Employees leave 
	public List<LeaveRequest> getEmployeeLeave (Long employeeId) {
		String sql = """
				SELECT * FROM leave_requests lr
				JOIN employees e 
				ON lr.employee_id = e.employee_id
				WHERE lr.employee_id = ?
				""";
		return jdbcTemplate.query(sql, leaveRequestRowMapper, employeeId);
				
	}
	
	//get pending leave 
	public List<LeaveRequest> getPendingLeaves () {
		String sql = """
				SELECT * FROM leave_requests lr
				JOIN employees e
				ON lr.employee_id = e.employee_id
				WHERE lr.status = 'PENDING'
				""";
		return jdbcTemplate.query(sql,leaveRequestRowMapper);
				
	}
	
	//get approved leave
	public List<LeaveRequest> getLeavesByStatus (LeaveStatus status) {
		String sql = """
				SELECT * FROM leave_requests lr
				 LEFT JOIN employees e 
				 ON lr.employee_id = e.employee_id
				WHERE lr.status = ?
				""";
		return jdbcTemplate.query(sql, leaveRequestRowMapper, status.name());
				
	}
	
	//get leave by id
	public LeaveRequest getLeaveById (Long leaveId) {
		String sql = """
				SELECT * FROM leave_requests lr
				 LEFT JOIN employees e 
				 ON lr.employee_id = e.employee_id
				 WHERE lr.leave_id = ?
				""";
		List<LeaveRequest> leaveRequests = jdbcTemplate.query(sql, leaveRequestRowMapper, leaveId);
		return leaveRequests.isEmpty() ? null : leaveRequests.get(0);
		
				
	}
	
	//approve reject leave
	public int updateLeaveRequest (Long leaveId, LeaveStatus status,LeaveRequest leaveRequest) {
		String sql = """
				UPDATE leave_requests
				SET status = ?, manager_comments = ?
				WHERE leave_id = ?
				""";
		return jdbcTemplate.update(sql, 
				status.name(),
				leaveRequest.getManagerComments(), 
				leaveId);
	}
	
	//cancel future leave
	public int cancelLeave (Long leaveId) {
		String sql = """
				DELETE FROM leave_requests
				WHERE leave_id = ?
				AND start_date > CURRENT_DATE
				""";
		return jdbcTemplate.update(sql, leaveId);
	}
	
	//update leave information
	public int updateLeaveInformation (Long leaveId, LeaveRequest leaveRequest) {
		String sql = """
				UPDATE leave_requests
				SET leave_type = ?, 
				start_date = ?, 
				end_date = ?, 
				reason = ?
				WHERE leave_id = ?
				AND status = 'PENDING'
				""";
		return jdbcTemplate.update(sql, 
				leaveRequest.getLeaveType(),
				java.sql.Date.valueOf(leaveRequest.getStartDate()),
				java.sql.Date.valueOf(leaveRequest.getEndDate()),
				leaveRequest.getReason(),
				leaveId);
	}

}
