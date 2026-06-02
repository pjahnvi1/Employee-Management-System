package com.employeemanagementsystem.Empsys.dto;

import com.fasterxml.jackson.annotation.JsonInclude;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)

public class EmployeeDto {
	
	private Long employeeId;
	
	private String employeeName;
	
	private String email;
	
	private Double salary;
	
	//department details
	private String departmentName;
	
	private Long departmentId;
	
	//manager details
	private String managerName;
	
	private Long managerId;
		
}
