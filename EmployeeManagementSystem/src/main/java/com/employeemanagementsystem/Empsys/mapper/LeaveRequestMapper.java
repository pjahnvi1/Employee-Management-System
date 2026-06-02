package com.employeemanagementsystem.Empsys.mapper;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

import org.springframework.stereotype.Component;

import com.employeemanagementsystem.Empsys.dto.LeaveRequestDto;
import com.employeemanagementsystem.Empsys.entities.Employee;
import com.employeemanagementsystem.Empsys.entities.LeaveRequest;
import com.employeemanagementsystem.Empsys.enums.LeaveStatus;

@Component
public class LeaveRequestMapper {
	
	
	//entity -> dto
	public LeaveRequestDto mapToDto (LeaveRequest leaveRequest) {
		LeaveRequestDto dto = new LeaveRequestDto();
		dto.setLeaveId(leaveRequest.getLeaveId());
		dto.setLeaveType(leaveRequest.getLeaveType());
		dto.setStartDate(leaveRequest.getStartDate());
		dto.setEndDate(leaveRequest.getEndDate());
		dto.setReason(leaveRequest.getReason());
		dto.setStatus(leaveRequest.getStatus());
		dto.setManagerComments(leaveRequest.getManagerComments());
		//emploiyee details
		if (leaveRequest.getEmployee() != null) {
			dto.setEmployeeId(leaveRequest.getEmployee().getEmployeeId());
			dto.setEmployeeName(leaveRequest.getEmployee().getEmployeeName());
		}
		
		//total leave days
		LocalDate startDate = LocalDate.parse(leaveRequest.getStartDate());
		LocalDate endDate = LocalDate.parse(leaveRequest.getEndDate());
		long totalDays = ChronoUnit.DAYS.between(startDate, endDate) + 1; 
		
		dto.setTotalLeaveDays(totalDays);
		
		return dto;
	}
	
	//Dto -> entity
	public LeaveRequest mapToEntity (LeaveRequestDto dto) {
		LeaveRequest leaveRequest = new LeaveRequest();
		leaveRequest.setLeaveId(dto.getLeaveId());
		leaveRequest.setLeaveType(dto.getLeaveType());
		leaveRequest.setStartDate(dto.getStartDate());
		leaveRequest.setEndDate(dto.getEndDate());
		leaveRequest.setReason(dto.getReason());
		leaveRequest.setStatus(dto.getStatus());
		leaveRequest.setManagerComments(dto.getManagerComments());
		
		return leaveRequest;
		
	}

}
