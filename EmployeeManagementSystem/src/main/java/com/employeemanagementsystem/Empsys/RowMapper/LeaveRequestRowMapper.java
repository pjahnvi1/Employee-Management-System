package com.employeemanagementsystem.Empsys.RowMapper;

import java.sql.ResultSet;
import java.sql.SQLException;

import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Component;

import com.employeemanagementsystem.Empsys.entities.Employee;
import com.employeemanagementsystem.Empsys.entities.LeaveRequest;
import com.employeemanagementsystem.Empsys.enums.LeaveStatus;

@Component
public class LeaveRequestRowMapper implements RowMapper<LeaveRequest> {

	@Override
	//ResultSet -> entity
		public LeaveRequest mapRow (ResultSet rs, int rowNum) throws SQLException {
			LeaveRequest leaveRequest = new LeaveRequest();
			
			leaveRequest.setLeaveId(rs.getLong("leave_id"));
			leaveRequest.setLeaveType(rs.getString("leave_type"));
			leaveRequest.setStartDate(rs.getString("start_date"));
			leaveRequest.setEndDate(rs.getString("end_date"));
			leaveRequest.setReason(rs.getString("reason"));
			leaveRequest.setStatus(LeaveStatus.valueOf(rs.getString("status")));
			leaveRequest.setManagerComments(rs.getString("manager_comments"));
			
			Employee employee = new Employee();
			employee.setEmployeeId(rs.getLong("employee_id"));
			employee.setEmployeeName(rs.getString("employee_name"));
			leaveRequest.setEmployee(employee);
			
			return leaveRequest;
		}
	

}
