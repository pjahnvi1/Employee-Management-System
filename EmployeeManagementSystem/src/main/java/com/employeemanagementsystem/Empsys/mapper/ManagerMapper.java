package com.employeemanagementsystem.Empsys.mapper;

import java.util.ArrayList;
import java.util.List;

import org.springframework.stereotype.Component;

import com.employeemanagementsystem.Empsys.dto.EmployeeDto;
import com.employeemanagementsystem.Empsys.dto.ManagerDto;
import com.employeemanagementsystem.Empsys.entities.Employee;
import com.employeemanagementsystem.Empsys.entities.Manager;

@Component
public class ManagerMapper {
	
	
	//Entity --> Dto
	public  ManagerDto mapToDto(Manager manager) {
		ManagerDto dto = new ManagerDto();
		dto.setManagerId(manager.getManagerId());
		dto.setManagerName(manager.getManagerName());
		dto.setEmail(manager.getEmail());
		
		//employees mapping
		List<EmployeeDto> employeeDtos = new ArrayList<>();
		if (manager.getEmployees() != null) {
			for (Employee employee : manager.getEmployees()) {
				
				EmployeeDto employeeDto = new EmployeeDto();
				
				employeeDto.setEmployeeId(employee.getEmployeeId());
				employeeDto.setEmployeeName(employee.getEmployeeName());
				employeeDto.setEmail(employee.getEmail());
				employeeDto.setSalary(employee.getSalary());
				employeeDtos.add(employeeDto);
			}
		}
		dto.setEmployees(employeeDtos);
		return dto;
	}
	
	//Dto --> Entity
	public Manager mapToEntity(ManagerDto managerDto) {
		Manager manager = new Manager();
		manager.setManagerId(managerDto.getManagerId());
		manager.setManagerName(managerDto.getManagerName());
		manager.setEmail(managerDto.getEmail());
		return manager;
	}

}
