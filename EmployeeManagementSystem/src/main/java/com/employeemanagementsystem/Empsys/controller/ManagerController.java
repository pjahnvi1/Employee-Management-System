package com.employeemanagementsystem.Empsys.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.employeemanagementsystem.Empsys.dto.EmployeeDto;
import com.employeemanagementsystem.Empsys.dto.ManagerDto;
import com.employeemanagementsystem.Empsys.iservice.IManagerService;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@RestController
@RequestMapping("/api/managers")
@Slf4j
public class ManagerController {
	
	@Autowired
	private IManagerService managerService;
	
	// add manager
	@PostMapping("/add")
	public ResponseEntity<ManagerDto> addManager(@RequestBody ManagerDto managerDto) {
		log.info("POST /add manager request received");
		ManagerDto savedManager = managerService.addManager(managerDto);
		
		log.info("Manager added successfully with id: {}", savedManager.getManagerId());
		
		return new ResponseEntity<>(savedManager, HttpStatus.CREATED);
	}
	
	// get manager by id
	@GetMapping("/{managerId}")
	public ResponseEntity<ManagerDto> getManagerById(@PathVariable Long managerId) {
		log.info("GET manager request received for manager id: {}", managerId);
		
		ManagerDto managerDto = managerService.getManagerById(managerId);
		
		log.info("Manager retrieved successfully for  manager id: {}", managerId);
		
		return ResponseEntity.ok(managerDto);
	}
	
	//Get all managers
	@GetMapping("/all")
	public ResponseEntity<List<ManagerDto>> getAllManagers() {
		log.info("GET all managers request received");
		
		List<ManagerDto> managers = managerService.getAllManagers();
		
		log.info("All managers retrieved successfully, count: {}", managers.size());
		
		return ResponseEntity.ok(managers);
	}
	
	//update manager
	@PutMapping("/update/{managerId}")
	public ResponseEntity<ManagerDto> updateManager(@PathVariable Long managerId, @RequestBody ManagerDto managerDto) {
		log.info("PUT update manager request received for manager id: {}", managerId);
		
		ManagerDto updatedManager = managerService.updateManager(managerId, managerDto);
		
		log.info("Manager updated successfully for manager id: {}", managerId);
		
		return ResponseEntity.ok(updatedManager);
	}
	
	//delete manager
	@DeleteMapping("/delete/{managerId}")
	public ResponseEntity<String> deleteManager(@PathVariable Long managerId) {
		log.info("DELETE manager request received for manager id: {}", managerId);
		
		managerService.deleteManagerById(managerId);
		
		log.info("Manager deleted successfully for manager id: {}", managerId);
		
		return ResponseEntity.ok("Manager deleted successfully");
	}
	
	//get employees by manager id
	@GetMapping("/{managerId}/employees")
	public ResponseEntity<List<EmployeeDto>> getEmployeesByManagerId(@PathVariable Long managerId) {
		
		log.info("GET employees by manager id request received for manager id: {}", managerId);
		
		List<EmployeeDto> employees = managerService.getEmployeesByManagerId(managerId);
		
		log.info("Employees retrieved successfully for manager id: {}, count: {}", managerId, employees.size());
		
		return ResponseEntity.ok(employees);
	}
	
	//delete employee from manager
	@DeleteMapping("/{managerId}/employees/{employeeId}")
	public ResponseEntity<String> deleteEmployeeFromManager(@PathVariable Long managerId, @PathVariable Long employeeId) {
		
		log.info("DELETE employee from manager request received for manager id: {} and employee id: {}", managerId, employeeId);
		
		managerService.deleteEmployeeFromManager(managerId, employeeId);
		
		log.info("Employee deleted from manager successfully for manager id: {} and employee id: {}", managerId, employeeId);
		
		return ResponseEntity.ok("Employee deleted from manager successfully");
	}
	
	//assign employee to manager
	@PutMapping("/{managerId}/employees/{employeeId}")
	public ResponseEntity<String> assignEmployeeToManager(@PathVariable Long managerId, @PathVariable Long employeeId) {
		
		log.info("PUT assign employee to manager request received for manager id: {} and employee id: {}", managerId, employeeId);
		managerService.assignEmployeeToManager(managerId, employeeId);
		
		log.info("Employee assigned to manager successfully for manager id: {} and employee id: {}", managerId, employeeId);
		
		return ResponseEntity.ok("Employee assigned to manager successfully");
	}

}
