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
import com.employeemanagementsystem.Empsys.service.EmployeeService;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@RestController
@RequestMapping("/api/employees")
@Slf4j

public class EmployeeController {
	
	@Autowired
	private EmployeeService employeeService;
	
	// add employee
	@PostMapping("/add")
	public ResponseEntity<EmployeeDto> addEmployee(@RequestBody EmployeeDto employeeDto) {
		log.info("POST / add called");
		
		EmployeeDto savedEmployee = employeeService.addEmployee(employeeDto);
		log.info("Employee added successfully with id");
		
		return new ResponseEntity<>(savedEmployee, HttpStatus.CREATED);
	}
	
	// get all employees
	@GetMapping
	public ResponseEntity<List<EmployeeDto>> getAllEmployees() {
		log.info("GET / called to retrieve all employees");
		return ResponseEntity.ok(employeeService.getAllEmployees());
	}
	
	//get employee by id
	@GetMapping("/{employeeId}")
	public ResponseEntity<EmployeeDto> getEmployeeById(@PathVariable Long employeeId) {
		log.info("GET /{} called to retrieve employee by id", employeeId);
		EmployeeDto employeeDto = employeeService.getEmployeeById(employeeId);
		
		return ResponseEntity.ok(employeeService.getEmployeeById(employeeId));
	}
	
	// update employee
	@PutMapping("/update/{employeeId}")
	public ResponseEntity<EmployeeDto> updateEmployee(@PathVariable Long employeeId, @RequestBody EmployeeDto employeeDto) {
		log.info("PUT /update/{} called to update employee", employeeId);
		EmployeeDto updatedEmployee = employeeService.updateEmployee(employeeId, employeeDto);
		
		return ResponseEntity.ok(updatedEmployee);
	}
	
	// delete employee
	@DeleteMapping("/delete/{employeeId}")
	public ResponseEntity<String> deleteEmployee(@PathVariable Long employeeId) {
		log.info("DELETE /delete/{} called to delete employee", employeeId);
		employeeService.deleteEmployeeById(employeeId);
		
		return ResponseEntity.ok("Employee deleted successfully");
	}
	
	

}
