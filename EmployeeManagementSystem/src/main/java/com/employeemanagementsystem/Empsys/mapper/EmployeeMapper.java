package com.employeemanagementsystem.Empsys.mapper;

import java.sql.ResultSet;
import java.sql.SQLException;

import org.springframework.stereotype.Component;

import com.employeemanagementsystem.Empsys.dto.EmployeeDto;
import com.employeemanagementsystem.Empsys.entities.Department;
import com.employeemanagementsystem.Empsys.entities.Employee;
import com.employeemanagementsystem.Empsys.entities.Manager;

@Component
public class EmployeeMapper {
	
	
	
	//Entity --> Dto
	public EmployeeDto mapToDto(Employee employee) {
		EmployeeDto dto = new EmployeeDto();
		dto.setEmployeeId(employee.getEmployeeId());
		dto.setEmployeeName(employee.getEmployeeName());
		dto.setEmail(employee.getEmail());
		dto.setSalary(employee.getSalary());
		
		if (employee.getDepartment() != null) {
			dto.setDepartmentId(employee.getDepartment().getDepartmentId());
			dto.setDepartmentName(employee.getDepartment().getDepartmentName());
		}
		
		if (employee.getManager() != null) {
			dto.setManagerId(employee.getManager().getManagerId());
			dto.setManagerName(employee.getManager().getManagerName());
		}
		
		return dto;
	}
	
	//Dto --> Entity
	public Employee mapToEntity(EmployeeDto employeeDto) {
		Employee employee = new Employee();
		employee.setEmployeeId(employeeDto.getEmployeeId());
		employee.setEmployeeName(employeeDto.getEmployeeName());
		employee.setEmail(employeeDto.getEmail());
		employee.setSalary(employeeDto.getSalary());
		
		if (employeeDto.getDepartmentId() != null) {
			Department department = new Department();
			department.setDepartmentId(employeeDto.getDepartmentId());
			department.setDepartmentName(employeeDto.getDepartmentName());
			employee.setDepartment(department);
		}
		
		if (employeeDto.getManagerId() != null) {
			Manager manager = new Manager();
			manager.setManagerId(employeeDto.getManagerId());
			manager.setManagerName(employeeDto.getManagerName());
			employee.setManager(manager);
		}
		
		return employee;
	}
}
