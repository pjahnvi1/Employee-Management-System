package com.employeemanagementsystem.Empsys.dto;

import java.util.List;

import com.fasterxml.jackson.annotation.JsonInclude;

import lombok.Data;

@Data

public class ManagerDto {
	
	private Long managerId;
	
	private String managerName;
	
	private String email;
	
	@JsonInclude(JsonInclude.Include.NON_EMPTY)
	private List<EmployeeDto> employees;

}
