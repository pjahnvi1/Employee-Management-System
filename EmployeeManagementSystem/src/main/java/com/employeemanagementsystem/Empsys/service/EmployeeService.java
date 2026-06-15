package com.employeemanagementsystem.Empsys.service;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.employeemanagementsystem.Empsys.dto.EmployeeDto;
import com.employeemanagementsystem.Empsys.entities.Department;
import com.employeemanagementsystem.Empsys.entities.Employee;
import com.employeemanagementsystem.Empsys.entities.Manager;
import com.employeemanagementsystem.Empsys.exception.BadRequestException;
import com.employeemanagementsystem.Empsys.exception.DuplicateResourceException;
import com.employeemanagementsystem.Empsys.exception.ResourceNotFoundException;
import com.employeemanagementsystem.Empsys.iservice.IEmployeeService;
import com.employeemanagementsystem.Empsys.mapper.EmployeeMapper;
import com.employeemanagementsystem.Empsys.repository.DepartmentRepository;
import com.employeemanagementsystem.Empsys.repository.EmployeeRepository;
import com.employeemanagementsystem.Empsys.repository.ManagerRepository;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Service
@Slf4j
public class EmployeeService implements IEmployeeService{
	
	@Autowired
	private  EmployeeRepository employeeRepository;
	
	@Autowired
	private  DepartmentRepository departmentRepository;
	
	@Autowired
	private  ManagerRepository managerRepository;
	
	@Autowired
	private  EmployeeMapper employeeMapper;

	//add employee
	@Override
	public EmployeeDto addEmployee(EmployeeDto employeeDto) {
		log.info("Received request to add employee");
		
		//validation
		
		Employee existingEmployee = employeeRepository.getEmployeeByEmail(employeeDto.getEmail());
		
		if(existingEmployee != null) {
			log.warn("Duplicate email found: {}", employeeDto.getEmail());
			throw new DuplicateResourceException("Employee email already exists: " + employeeDto.getEmail());
		}
		
		if(employeeDto.getEmployeeName() == null || employeeDto.getEmployeeName().isEmpty()) {
			log.warn("Invalid employee name received: {}", employeeDto.getEmployeeName());
			throw new BadRequestException("Employee name cannot be null or empty");
		}
		
		if(employeeDto.getSalary()==null||employeeDto.getSalary()<=0) {
			log.warn("Invalid salary receieved: {}", employeeDto.getSalary());
			throw new BadRequestException("Salary cannot be null or negative");
		}
		log.info("Adding employee with email: {}", employeeDto);
		
		
		//fetch department
		log.info("Fetching department with id: {}", employeeDto.getDepartmentId());
		Department department = departmentRepository.getDepartmentById(employeeDto.getDepartmentId());
		
		if(department == null) {
			log.warn("Department not found with id: {}", employeeDto.getDepartmentId());
			throw new ResourceNotFoundException("Department not found with id: " + employeeDto.getDepartmentId());
		}
		log.info("department found: {}", department);
		
		
		//fetch manager
		Manager manager = managerRepository.getManagerById(employeeDto.getManagerId());
		if(manager == null) {
			log.warn("Manager not found with id: {}", employeeDto.getManagerId());
			throw new ResourceNotFoundException("Manager not found with id: " + employeeDto.getManagerId());
		}
		log.info("manager found: {}", manager);
		
		
		//creating entity object from dto
		Employee employee = new Employee();
		employee.setEmployeeName(employeeDto.getEmployeeName());
		employee.setEmail(employeeDto.getEmail());
		employee.setSalary(employeeDto.getSalary());
		employee.setDepartment(department);
		employee.setManager(manager);
		
		log.info("Saving employee with email: {}", employee.getEmail());
		employeeRepository.addEmployee(employee);
		
		log.info("Employee saved with id: {}", employee.getEmployeeId());
		
		return employeeMapper.mapToDto(employee);
	}
	
	
	//get all employees
	@Override
	public List<EmployeeDto> getAllEmployees() {
		log.info("Received request to get all employees");
		
		List<Employee> employees = employeeRepository.getAllEmployees();
		
		List<EmployeeDto> employeeDto = employees.stream()
				.map(employeeMapper::mapToDto)
				.toList();
		log.info("Returning {} employees", employeeDto.size());
		
		return employeeDto;
	}
	
	
	//get employee by id
	@Override
	public EmployeeDto getEmployeeById(Long employeeId) {
		log.info("Received request to get employee by id: {}", employeeId);
		Employee employee = employeeRepository.getEmployeeById(employeeId);
		if(employee == null) {
			log.warn("Employee not found with id: {}", employeeId);
			throw new ResourceNotFoundException("Employee not found with id: " + employeeId);
		}
		
		log.info("Employee found with id: {}", employeeId);
		return employeeMapper.mapToDto(employee);
	}
	
	
	//update employee
	@Override
	public EmployeeDto updateEmployee(Long employeeId, EmployeeDto employeeDto) {
		log.info("Received request to update employee with id: {}", employeeId);
		
		Employee existingEmployee = employeeRepository.getEmployeeById(employeeId);
		
		if(existingEmployee == null) {
			log.warn("Employee not found with id: {}", employeeId);
			throw new ResourceNotFoundException("Employee not found with id: " + employeeId);
		}
		
		//validation
				if(employeeDto.getEmployeeName() == null || employeeDto.getEmployeeName().isEmpty()) {
					
					log.warn("Invalid employee name received: {}", employeeDto.getEmployeeName());
					
					throw new BadRequestException("Employee name cannot be null or empty");
				}
				
				if(employeeDto.getSalary()==null||employeeDto.getSalary()<=0) {
					
					log.warn("Invalid salary received: {}", employeeDto.getSalary());
					
					throw new BadRequestException("Salary cannot be negative");
				}
				
				if(!employeeDto.getEmail().matches("^[A-Za-z0-9+_.-]+@(.+)$")) {
					log.warn("Invalid email format received: {}", employeeDto.getEmail());
					
					throw new BadRequestException("Invalid email format: ");
				}
		
		
		//checking duplicate email
		Boolean isDuplicateEmail = employeeRepository.getAllEmployees()
				.stream()
				.anyMatch(employee -> employee.getEmail().equals(employeeDto.getEmail()) && !employee.getEmployeeId().equals(employeeId));
		if(isDuplicateEmail) {
			
			log.warn("Duplicate email found: {}", employeeDto.getEmail());
			throw new DuplicateResourceException("Employee email already exists: " + employeeDto.getEmail());
		}
		
		//fetch department
		Department department = departmentRepository.getDepartmentById(employeeDto.getDepartmentId());
		if(department == null) {
			log.warn("Department not found with id: {}", employeeDto.getDepartmentId());
			throw new ResourceNotFoundException("Department not found with id: ");
		}
		
		//fetch manager
		Manager manager = managerRepository.getManagerById(employeeDto.getManagerId());
		if(manager == null) {
			log.warn("Manager not found with id: {}", employeeDto.getManagerId());
			throw new ResourceNotFoundException("Manager not found with id: ");
		}
		
		//update employee details
		existingEmployee.setEmployeeName(employeeDto.getEmployeeName());
		existingEmployee.setEmail(employeeDto.getEmail());
		existingEmployee.setSalary(employeeDto.getSalary());
		existingEmployee.setDepartment(department);
		existingEmployee.setManager(manager);
		log.info("Updating employee with id: {}", employeeId);
		
		employeeRepository.updateEmployee(existingEmployee);
		
		log.info("Employee updated with id: {}", employeeId);
		
		return employeeMapper.mapToDto(existingEmployee);
	}

	
	//delete employee by id
	@Override
	public void deleteEmployeeById(Long employeeId) {
		log.info("Received request to delete employee with id: {}", employeeId);
		
		Employee existingEmployee = employeeRepository.getEmployeeById(employeeId);
		if(existingEmployee == null) {
			
			log.warn("Employee not found with id: {}", employeeId);
			throw new ResourceNotFoundException("Employee not found with id: " + employeeId);
		}
		employeeRepository.deleteEmployeeById(employeeId);
		
	}
	
	

}
