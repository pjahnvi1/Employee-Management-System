package com.employeemanagementsystem.Empsys.service;

import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.employeemanagementsystem.Empsys.dto.LeaveRequestDto;
import com.employeemanagementsystem.Empsys.entities.Employee;
import com.employeemanagementsystem.Empsys.entities.LeaveRequest;
import com.employeemanagementsystem.Empsys.enums.LeaveStatus;
import com.employeemanagementsystem.Empsys.exception.BadRequestException;
import com.employeemanagementsystem.Empsys.exception.LeaveApprovalException;
import com.employeemanagementsystem.Empsys.exception.ResourceNotFoundException;
import com.employeemanagementsystem.Empsys.iservice.ILeaveRequestService;
import com.employeemanagementsystem.Empsys.mapper.LeaveRequestMapper;
import com.employeemanagementsystem.Empsys.repository.EmployeeRepository;
import com.employeemanagementsystem.Empsys.repository.LeaveRequestRepository;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Service
@Slf4j


public class LeaveRequestService implements ILeaveRequestService {
	
	@Autowired
	private  LeaveRequestRepository leaveRequestRepository;
	
	@Autowired
	private  EmployeeRepository employeeRepository;
	
	@Autowired
	private  LeaveRequestMapper leaveRequestMapper;
	
	//method to apply for leave
	@Override
	public LeaveRequestDto applyLeave(Long employeeId, LeaveRequestDto leaveRequestDto) {
		log.info("Received request to apply for leave for employee id: {}", employeeId);
		
		Employee employee = employeeRepository.getEmployeeById(employeeId);
		
		if (employee == null) {
			log.warn("Employee not found with id: {}", employeeId);
			throw new ResourceNotFoundException("Employee not found with id: ");
	}
		
		//date validation
		LocalDate startDate = LocalDate.parse(leaveRequestDto.getStartDate());
		LocalDate endDate = LocalDate.parse(leaveRequestDto.getEndDate());
		
		//past Leave not allowed
		if (startDate.isBefore(LocalDate.now()) || endDate.isBefore(LocalDate.now())) {
			log.warn("Invalid leave data.Start Date:{}, End Date: {}", startDate, endDate);
			throw new BadRequestException(" End dates cannot be before start date");
		}
		
		//end date cannot be before start date
		if (endDate.isBefore(startDate)) {
			log.warn("Invalid leave data.Start Date:{}, End Date: {}", startDate, endDate);
			throw new BadRequestException(" End dates cannot be before start date");
		}
		
		//Overlapping leave check
		List<LeaveRequest> existingLeaves = leaveRequestRepository.getEmployeeLeave(employeeId);
		boolean overlappingLeave = existingLeaves.stream().anyMatch(leave ->
				!endDate.isBefore(LocalDate.parse(leave.getStartDate())) 
				&& !startDate.isAfter(LocalDate.parse(leave.getEndDate())));
		
		if (overlappingLeave) {
			
			log.warn("Overlapping leave request found for employee id: {}", employeeId);
			
			throw new BadRequestException("Overlapping leave request exists for the given dates");
		}
		
		//Dto -> entity
		LeaveRequest leaveRequest = leaveRequestMapper.mapToEntity(leaveRequestDto);
		
		leaveRequest.setEmployee(employee);
		leaveRequest.setStatus(LeaveStatus.PENDING);
		
		log.info("Applying for leave for employee id: {} with start date: {} and end date: {}", employeeId, leaveRequestDto.getStartDate(), leaveRequestDto.getEndDate());
		leaveRequestRepository.addLeaveRequest(leaveRequest);
		
		log.info("Leave Applied successfully for employee id: {}", employeeId);
		
		return leaveRequestMapper.mapToDto(leaveRequest);
		
	}

	//Get employee leaves
	@Override
	public List<LeaveRequestDto> getEmployeeLeaves(Long employeeId) {
		log.info("Received request to get leaves for employee id: {}", employeeId);
		
		List<LeaveRequestDto> leaveDto = leaveRequestRepository
				.getEmployeeLeave(employeeId)
				.stream()
				.map(leaveRequestMapper ::mapToDto)
				.collect(Collectors.toList());
		
		log.info("Total leave records found for employee {} : {}", leaveDto.size(), employeeId);
		
		return leaveDto;
	}
	
	//Get pending leaves
	@Override
	public List<LeaveRequestDto> getPendingLeaves() {
		log.info("Received request to get pending leaves");
		
		List<LeaveRequestDto> pendingLeaves = leaveRequestRepository
				.getPendingLeaves()
				.stream()
				.map(leaveRequestMapper ::mapToDto)
				.collect(Collectors.toList());
		
		log.info("Total pending leave records found: {}", pendingLeaves.size());
		
		return pendingLeaves;
	}
	
	//get approved leaves
	@Override
	public List<LeaveRequestDto> getApprovedLeaves() {
		log.info("Received request to get approved leaves");
		
		List<LeaveRequest> leaves = leaveRequestRepository.getLeavesByStatus(LeaveStatus.APPROVED);
		
		return leaves.stream()
				.map(leaveRequestMapper::mapToDto)
				.collect(Collectors.toList());
	}
	
	//approve leave 
	@Override
	public LeaveRequestDto approveLeaveRequest(Long leaveId, String managerComments) {
		log.info("Received request to approve leave with id: {}", leaveId);
		
		 LeaveRequest leaveRequest = leaveRequestRepository.getLeaveById(leaveId);
		 
		 if (leaveRequest == null) {
			 log.warn("Leave request not found with id: {}", leaveId);
			 throw new ResourceNotFoundException("Leave request not found with id: ");
		 }
		 
		 //already approved 
		 if (leaveRequest.getStatus() == LeaveStatus.APPROVED) {
			 log.warn("Leave request with id: {} is already approved", leaveId);
			 throw new LeaveApprovalException("Leave request is already approved");
		 }
		 
		 //already rejected
		 if (leaveRequest.getStatus() == LeaveStatus.REJECTED) {
			 log.warn("Leave request with id: {} is already rejected", leaveId);
			 throw new LeaveApprovalException("Leave request is already rejected");
		 }
		 
		 leaveRequest.setStatus(LeaveStatus.APPROVED);
		 leaveRequest.setManagerComments(managerComments);
		 
		 leaveRequestRepository.updateLeaveRequest(leaveId, LeaveStatus.APPROVED, leaveRequest);
		 
		 log.info("Leave request with id: {} approved successfully", leaveId);
		
		 Employee employee = employeeRepository.getEmployeeById(leaveRequest.getEmployee().getEmployeeId());
		 leaveRequest.setEmployee(employee);
		 
		 return leaveRequestMapper.mapToDto(leaveRequest);
	}
	
	//reject leave
	@Override
	public LeaveRequestDto rejectLeaveRequest(Long leaveId, String managerComments) {
		 log.info("Rejecting leave request id: {}", leaveId);
		 LeaveRequest leaveRequest = leaveRequestRepository.getLeaveById(leaveId);
		 
		 if (leaveRequest == null) {
			 log.warn("Leave request not found with id: {}", leaveId);
			 throw new ResourceNotFoundException("Leave request not found with id: ");
		 }
		 
		 //already rejected
		 if (leaveRequest.getStatus() == LeaveStatus.REJECTED) {
			 log.warn("Leave request already rejected: {}", leaveId);
			 throw new LeaveApprovalException("Leave request is already rejected");
		 }
		 //approved leave cannot be rejected
		 if (leaveRequest.getStatus() == LeaveStatus.APPROVED) {
			 log.warn("Approved leave cannot be rejected: {}", leaveId);
			 throw new LeaveApprovalException("Approved leave request cannot be rejected");
		 }
		 
		 //update status
		 leaveRequest.setStatus(LeaveStatus.REJECTED);
		 leaveRequest.setManagerComments(managerComments);
		 
		 leaveRequestRepository.updateLeaveRequest(leaveId, LeaveStatus.REJECTED, leaveRequest);
		 
		 log.info("Leave request rejected successfully. leave Id: {}", leaveId);
		 
		 Employee employee = employeeRepository.getEmployeeById(leaveRequest.getEmployee().getEmployeeId());
		 leaveRequest.setEmployee(employee);
		 
		 return leaveRequestMapper.mapToDto(leaveRequest);
	}
	
	//cancel future leave
	@Override
	public void cancelLeaves(Long leaveId) {
		log.info("Received request to cancel leave with id: {}", leaveId);
		 LeaveRequest leaveRequest = leaveRequestRepository.getLeaveById(leaveId);
		 
		 if (leaveRequest == null) {
			 log.warn("Leave request not found with id: {}", leaveId);
			 throw new ResourceNotFoundException("Leave request not found with id: ");
		 }
		 
		 LocalDate startDate = LocalDate.parse(leaveRequest.getStartDate());
		 
		 //past leave cannot be cancelled
		 if (startDate.isBefore(LocalDate.now())) {
			 log.warn("Cannot cancel past leave with id: {}", leaveId);
			 throw new BadRequestException("Cannot cancel past or ongoing leave");
			
		 }
		 
		 leaveRequestRepository.cancelLeave(leaveId);
		 log.info("Leave request cancelled successfully. Leave Id: {}", leaveId);
		
		
	}

	@Override
	public LeaveRequestDto updateLeaveInformation(Long leaveId, LeaveRequestDto leaveRequestDto) {
		
		LeaveRequest existingLeaveRequest = leaveRequestRepository.getLeaveById(leaveId);
		
		if (existingLeaveRequest == null) {
			log.warn("Leave request not found with id: {}", leaveId);
			throw new ResourceNotFoundException("Leave request not found with id: ");
		}
		
		//only pending leave can be updated
		if (existingLeaveRequest.getStatus() != LeaveStatus.PENDING) {
			log.warn("Only pending leave requests can be updated. Leave Id: {}", leaveId);
			throw new BadRequestException("Only pending leave requests can be updated");
		}
		
		existingLeaveRequest.setLeaveType(leaveRequestDto.getLeaveType());
		existingLeaveRequest.setStartDate(leaveRequestDto.getStartDate());
		existingLeaveRequest.setEndDate(leaveRequestDto.getEndDate());
		existingLeaveRequest.setReason(leaveRequestDto.getReason());
		
		int rows = leaveRequestRepository.updateLeaveInformation(leaveId, existingLeaveRequest);
		
		if (rows == 0) {
			
			log.warn("Failed to update leave request with id: {}", leaveId);
			
			throw new BadRequestException("Failed to update leave request. Please try again.");
		}
		
		Employee employee = employeeRepository.getEmployeeById(existingLeaveRequest.getEmployee().getEmployeeId());
		existingLeaveRequest.setEmployee(employee);
		
		return leaveRequestMapper.mapToDto(existingLeaveRequest);
	}

}
