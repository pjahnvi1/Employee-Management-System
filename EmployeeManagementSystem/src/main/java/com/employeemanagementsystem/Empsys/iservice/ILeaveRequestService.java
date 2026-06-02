package com.employeemanagementsystem.Empsys.iservice;

import java.util.List;

import com.employeemanagementsystem.Empsys.dto.LeaveRequestDto;

public interface ILeaveRequestService {
	
	LeaveRequestDto applyLeave(Long employeeId, LeaveRequestDto leaveRequestDto);
	
	
	List<LeaveRequestDto> getEmployeeLeaves(Long employeeId);
	
	List<LeaveRequestDto> getPendingLeaves();
	
	LeaveRequestDto approveLeaveRequest(Long leaveId, String managerComments);
	
	//Reject a leave request
	LeaveRequestDto rejectLeaveRequest(Long leaveId, String managerComments);
	
	void cancelLeaves(Long leaveId);


	List<LeaveRequestDto> getApprovedLeaves();
	
	LeaveRequestDto  updateLeaveInformation(Long leaveId, LeaveRequestDto leaveRequestDto);
	
	
}
