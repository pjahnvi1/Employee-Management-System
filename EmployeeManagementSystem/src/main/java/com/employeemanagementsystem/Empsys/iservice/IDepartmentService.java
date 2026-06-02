package com.employeemanagementsystem.Empsys.iservice;

import java.util.List;

import com.employeemanagementsystem.Empsys.dto.DepartmentDto;

public interface IDepartmentService {
	DepartmentDto addDepartment(DepartmentDto departmentDto);
	
	DepartmentDto upadteDepartment(Long departmentId,DepartmentDto departmentDto);
	
	DepartmentDto getDepartmentById(Long departmentId);
	
	//get all departments
	List<DepartmentDto> getAllDepartments();
	
	void deleteDepartmentById(Long departmentId);
	
	

}
