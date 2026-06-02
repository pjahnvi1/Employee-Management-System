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

import com.employeemanagementsystem.Empsys.dto.DepartmentDto;
import com.employeemanagementsystem.Empsys.iservice.IDepartmentService;


import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@RestController
@RequestMapping("/api/departments")
@Slf4j
public class DepartmentController {
	
	@Autowired
	private IDepartmentService departmentService;
	
	@PostMapping("/add")
	public ResponseEntity<DepartmentDto> addDepartment(@RequestBody DepartmentDto departmentDto) {
		log.info("POST /add called to add department");
		DepartmentDto savedDepartment = departmentService.addDepartment(departmentDto);
		
		log.info("Department added successfully with id");
		
		return new ResponseEntity<>(savedDepartment, HttpStatus.CREATED);
	}
	
	@GetMapping("/{departmentId}")
	public ResponseEntity<DepartmentDto> getDepartmentById(@PathVariable Long departmentId) {
		log.info("GET department called with id:", departmentId);
		DepartmentDto departmentDto = departmentService.getDepartmentById(departmentId);
		
		return new ResponseEntity<>(departmentDto, HttpStatus.OK);
	}
	
	@PutMapping("/update/{departmentId}")
	public ResponseEntity<DepartmentDto> updateDepartment(@PathVariable Long departmentId, @RequestBody DepartmentDto departmentDto) {
		log.info("PUT department called with id: {}", departmentId);
		DepartmentDto updatedDepartment = departmentService.upadteDepartment(departmentId, departmentDto);
		
		log.info("Department updated successfully with id: {}", departmentId);
		
		return new ResponseEntity<>(updatedDepartment, HttpStatus.OK);
	}
	
	@GetMapping("/all")
	public ResponseEntity<List<DepartmentDto>> getAllDepartments() {
		log.info("GET all departments called");
		List<DepartmentDto> departments = departmentService.getAllDepartments();
		
		return ResponseEntity.ok(departments);
	}
	
	@DeleteMapping("/delete/{departmentId}")
	public ResponseEntity<String> deleteDepartment(@PathVariable Long departmentId) {
		log.info("DELETE department called with id: {}", departmentId);
		departmentService.deleteDepartmentById(departmentId);
		
		log.info("Department deleted successfully with id: {}", departmentId);
		
		return ResponseEntity.ok("Department deleted successfully");
	}

}
