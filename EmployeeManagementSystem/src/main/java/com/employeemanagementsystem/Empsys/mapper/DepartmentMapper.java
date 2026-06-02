package com.employeemanagementsystem.Empsys.mapper;

import java.sql.ResultSet;
import java.sql.SQLException;

import org.springframework.stereotype.Component;

import com.employeemanagementsystem.Empsys.dto.DepartmentDto;
import com.employeemanagementsystem.Empsys.entities.Department;

@Component
public class DepartmentMapper {
	
	//Entity --> Dto
	public DepartmentDto mapToDto(Department department) {
		DepartmentDto dto = new DepartmentDto();
		dto.setDepartmentId(department.getDepartmentId());
		dto.setDepartmentName(department.getDepartmentName());
		return dto;
	}
	
	//Dto --> Entity
	public Department mapToEntity(DepartmentDto departmentDto) {
		Department department = new Department();
		department.setDepartmentName(departmentDto.getDepartmentName());
		department.setDepartmentId(departmentDto.getDepartmentId());
		return department;
	}
	
}
