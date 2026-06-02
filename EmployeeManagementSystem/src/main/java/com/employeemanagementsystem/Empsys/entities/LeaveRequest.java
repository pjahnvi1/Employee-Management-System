package com.employeemanagementsystem.Empsys.entities;

import com.employeemanagementsystem.Empsys.enums.LeaveStatus;

import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "leave_requests")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class LeaveRequest {
	
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	
	private Long leaveId;
	
	private String leaveType;
	
	private String startDate;
	
	private String endDate;
	
	private String reason;
	
	@Enumerated(EnumType.STRING)
	private LeaveStatus status;
	
	private String managerComments;
	
	//one leave request -> one employee
	@ManyToOne
	@JoinColumn(name = "employee_id")
	private Employee employee;

}
