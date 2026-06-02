package com.employeemanagementsystem.Empsys.controller;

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
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.employeemanagementsystem.Empsys.dto.LeaveRequestDto;
import com.employeemanagementsystem.Empsys.iservice.ILeaveRequestService;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@RestController
@RequestMapping("/api/leaves")
@Slf4j

public class LeaveRequestController {
	
	@Autowired
	private  ILeaveRequestService leaveRequestService;
	
	//Apply for leave
	@PostMapping("/apply/{employeeId}")
	public ResponseEntity<LeaveRequestDto> applyLeave(@PathVariable Long employeeId, 
			@RequestBody LeaveRequestDto leaveRequestDto) {
		log.info("POST apply leave request received {}", employeeId);
		
		LeaveRequestDto appliedLeave = leaveRequestService.applyLeave(employeeId, leaveRequestDto);
		
		log.info("Leave request applied successfully for employee id: {}", employeeId);
		
		return new ResponseEntity<>(appliedLeave, HttpStatus.CREATED);
	}
	
	//get employee leave
	@GetMapping("/employee/{employeeId}")
	public ResponseEntity<List<LeaveRequestDto>> getEmployeeLeaves(@PathVariable Long employeeId) {
		log.info("GET employee leaves called for employee id: {}", employeeId);
		
		return ResponseEntity.ok(leaveRequestService.getEmployeeLeaves(employeeId));
	}
	
	//get pending leave
	@GetMapping("/pending")
	public ResponseEntity<List<LeaveRequestDto>> getPendingLeaves() {
		log.info("GET pending leaves request received");
		
		return ResponseEntity.ok(leaveRequestService.getPendingLeaves());
	}
	
	//get Approved leave
	@GetMapping("/approved")
	public ResponseEntity<List<LeaveRequestDto>> getApprovedLeaves() {
		log.info("GET approved leaves request received");
		
		return ResponseEntity.ok(leaveRequestService.getApprovedLeaves());
	}
	
	//approve leave request
	@PutMapping("/approve/{leaveId}")
	public ResponseEntity<LeaveRequestDto> approveLeaveRequest(@PathVariable Long leaveId, 
			@RequestParam String managerComments) {
		log.info("Approve leave request recevied for leave id: {}", leaveId);
		return ResponseEntity.ok(leaveRequestService.approveLeaveRequest(leaveId, managerComments));
	}
	
	//reject leave request
	@PutMapping("/reject/{leaveId}")
	public ResponseEntity<LeaveRequestDto> rejectLeaveRequest(@PathVariable Long leaveId, 
			@RequestParam String managerComments) {
		log.info("Reject leave request received for leave id: {}", leaveId);
		return ResponseEntity.ok(leaveRequestService.rejectLeaveRequest(leaveId, managerComments));
	}
	
	//cancel future leave 
	@DeleteMapping("/cancel/{leaveId}")
	public ResponseEntity<String> cancelLeave(@PathVariable Long leaveId) {
		log.info("Cancel leave request received for leave id: {}", leaveId);
		leaveRequestService.cancelLeaves(leaveId);
		
		return ResponseEntity.ok("Leave request cancelled successfully");
	}
	
	//updating leave information 
	@PutMapping("/update/{leaveId}")
	public ResponseEntity<LeaveRequestDto> updateLeaveRequest(@PathVariable Long leaveId, 
			@RequestBody LeaveRequestDto leaveRequestDto) {
		log.info("Update leave request received for leave id: {}", leaveId);
		
		return ResponseEntity.ok(leaveRequestService.updateLeaveInformation(leaveId, leaveRequestDto));
	}

}
