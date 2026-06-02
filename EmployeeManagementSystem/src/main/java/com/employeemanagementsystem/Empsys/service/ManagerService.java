package com.employeemanagementsystem.Empsys.service;

import java.util.List;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.employeemanagementsystem.Empsys.dto.EmployeeDto;
import com.employeemanagementsystem.Empsys.dto.ManagerDto;
import com.employeemanagementsystem.Empsys.entities.Employee;
import com.employeemanagementsystem.Empsys.entities.Manager;
import com.employeemanagementsystem.Empsys.exception.BadRequestException;
import com.employeemanagementsystem.Empsys.exception.DuplicateResourceException;
import com.employeemanagementsystem.Empsys.exception.ResourceNotFoundException;
import com.employeemanagementsystem.Empsys.iservice.IManagerService;
import com.employeemanagementsystem.Empsys.mapper.EmployeeMapper;
import com.employeemanagementsystem.Empsys.mapper.ManagerMapper;
import com.employeemanagementsystem.Empsys.repository.ManagerRepository;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Service
@Slf4j
public class ManagerService implements IManagerService {
	
	@Autowired
	private  ManagerRepository managerRepository;
	
	@Autowired
	private  ManagerMapper managerMapper;
	
	@Autowired
	private  EmployeeMapper employeeMapper;

	
	//add manager
	@Override
	public ManagerDto addManager(ManagerDto managerDto) {
		log.info("Adding new manager with name: {}", managerDto.getEmail());
		
		// validation
		Manager existingManager = managerRepository.getManagerByEmail(managerDto.getEmail());
		if(existingManager != null) {
			log.warn("Duplicate email found: {}", managerDto.getEmail());
			throw new DuplicateResourceException("Manager email already exists: " + managerDto.getEmail());
		}
		
		
		if(managerDto.getManagerName() == null || managerDto.getManagerName().isEmpty()) {
			log.warn("Manager name is null or empty");
			throw new BadRequestException("Manager name cannot be null or empty");
		}
		
		if(managerDto.getEmail() == null || managerDto.getEmail().isEmpty()) {
			log.warn("Manager email is null or empty");
			throw new BadRequestException("Manager email cannot be null or empty");
		}
		
		// Dto --> Entity
		Manager manager = managerMapper.mapToEntity(managerDto);
		
		// save
		managerRepository.addManager(manager);
		log.info("Manager added successfully");
		
		// Entity --> Dto
		return managerMapper.mapToDto(manager);
	}
	
	//update manager
	@Override
	public ManagerDto updateManager(Long managerId, ManagerDto managerDto) {
		log.info("Updating manager with id: {}", managerId);
		
		//Validation
		if(managerDto.getManagerName() == null || managerDto.getManagerName().isEmpty()) {
			log.warn("Manager name is null or empty");
			throw new BadRequestException("Manager name cannot be null or empty");
		}
		
		if(managerDto.getEmail() == null || managerDto.getEmail().isEmpty()) {
			log.warn("Manager email is null or empty");
			throw new BadRequestException("Manager email cannot be null or empty");
		}
		
		//check if manager exists
		Manager existingManager = managerRepository.getManagerById(managerId);
		if(existingManager == null) {
			
			log.warn("Manager not found with id: {}", managerId);
			throw new BadRequestException("Manager not found with id: " + managerId);
		}
		
		//duplicate email check
		Manager managerByEmail = managerRepository.getManagerByEmail(managerDto.getEmail());
		
		if(managerByEmail != null && !managerByEmail.getManagerId().equals(managerId)) {
			
			log.warn("Duplicate email found: {}", managerDto.getEmail());
			throw new DuplicateResourceException("Manager email already exists: ");
		}
		
		//update values
		existingManager.setManagerName(managerDto.getManagerName());
		existingManager.setEmail(managerDto.getEmail());
		
		//update manager
		managerRepository.updateManager(managerId,existingManager);
		log.info("Manager updated successfully with id: {}", managerId);
		
		//Entity --> Dto
		return managerMapper.mapToDto(existingManager);
	}
	
	
	//get manager by id
	@Override
	public ManagerDto getManagerById(Long managerId) {
		log.info("Fetching manager with id: {}", managerId);
		
		//fetch manager 
		Manager manager = managerRepository.getManagerById(managerId);
		
		if(manager == null) {
			log.warn("Manager not found with id: {}", managerId);
			throw new BadRequestException("Manager not found with id: " + managerId);
		}
		//fetch employees under manager
		List<Employee> employees = managerRepository.getEmployeesUnderManager(managerId);
		
		//Set employee
		manager.setEmployees(employees);
		log.info("Manager found with id: {}", managerId,employees.size());
		
		//Entity --> Dto
		return managerMapper.mapToDto(manager);
		
	}
	
	//get all managers
	@Override
	public List<ManagerDto> getAllManagers() {
		log.info("Fetching all managers");
		List<Manager> managers = managerRepository.getAllManagers();
		
		//fetch employees under each manager
		managers.forEach(manager -> {
			List<Employee> employees = managerRepository.getEmployeesUnderManager(manager.getManagerId());
			manager.setEmployees(employees);
		});
		
		log.info("Total managers found: {}", managers.size());
		
		return managers.stream()
				.map(managerMapper::mapToDto)
				.collect(java.util.stream.Collectors.toList());
		
	}

	//delete manager by id
	@Override
	public void deleteManagerById(Long managerId) {
		log.info("Deleting manager with id: {}", managerId);
		
		//check if manager exists
		Manager existingManager = managerRepository.getManagerById(managerId);
		
		if(existingManager == null) {
			log.warn("Manager not found with id: {}", managerId);
			throw new ResourceNotFoundException("Manager not found with id: " + managerId);
		}
		//delete manager
		managerRepository.deleteManagerById(managerId);
		log.info("Manager deleted successfully with id: {}", managerId);
		
	}
	
	//get employees under a manager
	@Override
	public List<EmployeeDto> getEmployeesByManagerId(Long managerId) {
		log.info("Fetching employees under manager with id: {}", managerId);
		
		Manager manager = managerRepository.getManagerById(managerId);
		
		if(manager == null) {
			log.warn("Manager not found with id: {}", managerId);
			throw new ResourceNotFoundException("Manager not found with id: " + managerId);
		}
		
		//fetch employee
		List<Employee> employees = managerRepository.getEmployeesUnderManager(managerId);
		log.info("Total employees found under manager {}: {}", managerId, employees.size());
		
		
		//Entity --> Dto
		return employees.stream()
				.map(employeeMapper::mapToDto)
				.collect(Collectors.toList());
	}
	
	
	// delete employee under manager
	@Override
	public void deleteEmployeeFromManager(Long managerId, Long employeeId) {
		log.info("Deleting employee with id: {} from manager with id: {}", employeeId, managerId);
		
		//checking if manager exists
		Manager manager = managerRepository.getManagerById(managerId);
		if(manager == null) {
			log.warn("Manager not found with id: {}", managerId);
			throw new ResourceNotFoundException("Manager not found with id: " + managerId);
		}
		
		//delete employee under manager
		int rowsAffected = managerRepository.deleteEmployeesUnderManager(managerId, employeeId);
		
		if(rowsAffected == 0) {
			log.warn("Employee with id: {} not found under manager with id: {}", employeeId, managerId);
			throw new ResourceNotFoundException("Employee not found under manager");
		}
		log.info("Employee with id: {} deleted from manager with id: {}", employeeId, managerId);
		
	}

	@Override
	public void assignEmployeeToManager(Long managerId, Long employeeId) {
		log.info("Assigning employee with id: {} to manager with id: {}", employeeId, managerId);
		
		//checking if manager exists
		Manager manager = managerRepository.getManagerById(managerId);
		
		if(manager == null) {
			log.warn("Manager not found with id: {}", managerId);
			throw new ResourceNotFoundException("Manager not found with id: " + managerId);
		}
		
		//assign employee to manager
		int rowsAffected = managerRepository.assignEmployeeToManager(managerId, employeeId);
		
		if(rowsAffected == 0) {
			log.warn("Employee not found with id:{}", employeeId);
			throw new ResourceNotFoundException("Employee not found with id: " + employeeId);
		}
		
		log.info("Employee with id: {} assigned successfully to manager with id: {}", employeeId, managerId);
		
	}
	
	

}
