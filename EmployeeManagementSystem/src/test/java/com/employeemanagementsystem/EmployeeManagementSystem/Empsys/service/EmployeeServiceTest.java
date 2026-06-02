package com.employeemanagementsystem.EmployeeManagementSystem.Empsys.service;

import static org.mockito.ArgumentMatchers.any;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import com.employeemanagementsystem.Empsys.dto.EmployeeDto;
import com.employeemanagementsystem.Empsys.entities.Department;
import com.employeemanagementsystem.Empsys.entities.Employee;
import com.employeemanagementsystem.Empsys.entities.Manager;
import com.employeemanagementsystem.Empsys.mapper.EmployeeMapper;
import com.employeemanagementsystem.Empsys.repository.DepartmentRepository;
import com.employeemanagementsystem.Empsys.repository.EmployeeRepository;
import com.employeemanagementsystem.Empsys.repository.ManagerRepository;
import com.employeemanagementsystem.Empsys.service.EmployeeService;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
public class EmployeeServiceTest {

	@Mock 
	private EmployeeRepository employeeRepository;
	
	@Mock
	private DepartmentRepository departmentRepository;
	
	@Mock
	private ManagerRepository managerRepository;
	
	@Mock
	private EmployeeMapper employeeMapper;
	
	@InjectMocks
	private EmployeeService employeeService;
	
	private Employee employee;
	private EmployeeDto employeeDto;
	private Department department;
	private Manager manager;
	
	
	// Add test cases for addEmployee method
	@Test
	void testAddEmployeeSuccess() {
		
		EmployeeDto employeeDto = new EmployeeDto();
		employeeDto.setEmployeeName("Jahnvi Patel");
		employeeDto.setEmail("jahnvi@gmail.com");
		employeeDto.setSalary(30000.0);
		employeeDto.setDepartmentId(1L);
		employeeDto.setManagerId(1L);
		
		Department department = new Department();
		department.setDepartmentId(1L);
		
		Manager manager = new Manager();
		manager.setManagerId(1L);
		
		Employee employee = new Employee();
		
		when(employeeRepository.getEmployeeByEmail(employeeDto.getEmail())).thenReturn(null);
		when(departmentRepository.getDepartmentById(1L)).thenReturn(department);
		when(managerRepository.getManagerById(1L)).thenReturn(manager);
		when(employeeRepository.addEmployee(any(Employee.class))).thenReturn(employee);
		when(employeeMapper.mapToDto(any(Employee.class))).thenReturn(employeeDto);
		
		EmployeeDto result = employeeService.addEmployee(employeeDto);
		
		assertNotNull(result);
		verify(employeeRepository, times(1)).addEmployee(any(Employee.class));

}
}
