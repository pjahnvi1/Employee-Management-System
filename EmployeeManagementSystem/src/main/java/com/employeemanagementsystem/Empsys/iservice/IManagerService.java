package com.employeemanagementsystem.Empsys.iservice;

import java.util.List;

import com.employeemanagementsystem.Empsys.dto.EmployeeDto;
import com.employeemanagementsystem.Empsys.dto.ManagerDto;

public interface IManagerService {
	
	ManagerDto addManager(ManagerDto managerDto);
	
	ManagerDto updateManager(Long managerId, ManagerDto managerDto);
	
	ManagerDto getManagerById(Long managerId);
	
	List<ManagerDto> getAllManagers();
	
	void deleteManagerById(Long managerId);
	
	//get all employees under a manager
	List<EmployeeDto> getEmployeesByManagerId(Long managerId);
	
	//assign employee to manager
	void assignEmployeeToManager(Long managerId, Long employeeId);

	
	//delete employee from manager
	void deleteEmployeeFromManager(Long managerId, Long employeeId);

}
