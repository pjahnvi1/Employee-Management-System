package com.employeemanagementsystem.Empsys.iservice;

import java.util.List;

import com.employeemanagementsystem.Empsys.dto.EmployeeDto;
import com.employeemanagementsystem.Empsys.entities.Employee;

public interface IEmployeeService {
	EmployeeDto addEmployee(EmployeeDto employeeDto);
	
	List<EmployeeDto> getAllEmployees();
	
	EmployeeDto getEmployeeById(Long employeeId);
	
	EmployeeDto updateEmployee(Long employeeId, EmployeeDto employeeDto);
	
	void deleteEmployeeById(Long employeeId);
	
	

}
