package com.employeemanagementsystem.Empsys.service;

import java.util.List;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.employeemanagementsystem.Empsys.dto.DepartmentDto;
import com.employeemanagementsystem.Empsys.entities.Department;
import com.employeemanagementsystem.Empsys.exception.BadRequestException;
import com.employeemanagementsystem.Empsys.iservice.IDepartmentService;
import com.employeemanagementsystem.Empsys.mapper.DepartmentMapper;
import com.employeemanagementsystem.Empsys.repository.DepartmentRepository;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Service
@Slf4j
public class DepartmentService implements IDepartmentService{
	
	@Autowired
	private  DepartmentRepository departmentRepository;
	
	@Autowired
	private  DepartmentMapper departmentMapper;
	
	//add department
	@Override
	public DepartmentDto addDepartment(DepartmentDto departmentDto) {
		log.info("Received request to add department");
		//validation
		if(departmentDto.getDepartmentName() == null || departmentDto.getDepartmentName().isEmpty()) {
			log.warn("Invalid department name received: {}", departmentDto.getDepartmentName());
			
			throw new BadRequestException("Department name cannot be null or empty");
		}
		
		//Dto --> Entity
		Department department = departmentMapper.mapToEntity(departmentDto);
		
		//save 
		log.info("Saving department: {}", department.getDepartmentName());
		departmentRepository.addDepartment(department);
		log.info("Department saved successfully : {}", department.getDepartmentId());
		
		//Entity --> Dto
		return departmentMapper.mapToDto(department);
		
	}
	
	//update department
	@Override
	public DepartmentDto upadteDepartment(Long departmentId,DepartmentDto departmentdto) {
		log.info("Received request to update department with id: {}", departmentId);
		Department existingDepartment = departmentRepository.getDepartmentById(departmentId);
		
		if(existingDepartment == null) {
			log.warn("Department not found with id: {}", departmentId);
			throw new BadRequestException("Department not found with id: " + departmentId);
		}
		
		//dto -> entity
		existingDepartment.setDepartmentName(departmentdto.getDepartmentName());
		
		log.info("Updating department name too: {}", departmentdto.getDepartmentName());
		departmentRepository.updateDepartment(departmentId,existingDepartment);
		
		log.info("Department updated successfully with id: {}", departmentId);
			
		return departmentMapper.mapToDto(existingDepartment);
	}
	
	//get department by id
	@Override
	public DepartmentDto getDepartmentById(Long departmentId) {
		log.info("Received request to get department with id: {}", departmentId);
		Department department = departmentRepository.getDepartmentById(departmentId);
		
		if(department == null) {
			log.warn("Department not found with id: {}", departmentId);
			throw new BadRequestException("Department not found with id: " + departmentId);
		}
		return departmentMapper.mapToDto(department);
	}
	
	//get all departments
	@Override
	public List<DepartmentDto> getAllDepartments() {
		log.info("Received request to get all departments");
		
		List<Department> departments = departmentRepository.getAllDepartments();
		
		List<DepartmentDto> departmentDtos = departments.stream()
				.map(departmentMapper::mapToDto)
				.collect(Collectors.toList());
		
		log.info("Returning {} departments", departmentDtos.size());
		
		return departmentDtos;
		
	}

	//delete department by id
	@Override
	public void deleteDepartmentById(Long departmentId) {
		log.info("Received request to delete department with id: {}", departmentId);
		Department existingDepartment = departmentRepository.getDepartmentById(departmentId);
		
		if(existingDepartment == null) {
			log.warn("Department not found with id: {}", departmentId);
			throw new BadRequestException("Department not found with id: " + departmentId);
		}
		
		departmentRepository.deleteDepartment(departmentId);
		
	}
}
