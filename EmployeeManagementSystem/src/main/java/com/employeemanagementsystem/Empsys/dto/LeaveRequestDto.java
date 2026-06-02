package com.employeemanagementsystem.Empsys.dto;

import com.employeemanagementsystem.Empsys.enums.LeaveStatus;

import lombok.Data;

@Data
public class LeaveRequestDto {
	
	private Long leaveId;
	
	private String leaveType;
	
	private String startDate;
	
	private String endDate;
	
	private String reason;
	
	private LeaveStatus status;
	
	private String managerComments;
	
	private Long employeeId;
	
	private String employeeName;
	
	private Long totalLeaveDays;
	
	

}
