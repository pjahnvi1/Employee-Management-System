package com.employeemanagementsystem.Empsys.service;

import static org.mockito.ArgumentMatchers.any;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.mockito.Mockito.verifyNoInteractions;

import java.util.Arrays;
import java.util.List;

import static org.mockito.Mockito.doAnswer;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import com.employeemanagementsystem.Empsys.dto.EmployeeDto;
import com.employeemanagementsystem.Empsys.entities.Department;
import com.employeemanagementsystem.Empsys.entities.Employee;
import com.employeemanagementsystem.Empsys.entities.Manager;
import com.employeemanagementsystem.Empsys.exception.BadRequestException;
import com.employeemanagementsystem.Empsys.exception.DuplicateResourceException;
import com.employeemanagementsystem.Empsys.exception.ResourceNotFoundException;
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
	
	@BeforeEach
	 void setUp() {
        employee = new Employee();
        employee.setEmployeeId(1L);
        employee.setEmployeeName("Old Name");
        employee.setEmail("old@example.com");
        employee.setSalary(1000.0);

        employeeDto = new EmployeeDto();
        employeeDto.setEmployeeName("New Name");
        employeeDto.setEmail("new@example.com");
        employeeDto.setSalary(2000.0);
        employeeDto.setDepartmentId(10L);
        employeeDto.setManagerId(20L);
    }
	
	@Test
    void addEmployee_success() {
        EmployeeDto dto = new EmployeeDto();
        dto.setEmployeeName("John Doe");
        dto.setEmail("john.doe@example.com");
        dto.setSalary(50000.0);
        dto.setDepartmentId(10L);
        dto.setManagerId(20L);

        // duplicate check -> no existing employee
        when(employeeRepository.getEmployeeByEmail(dto.getEmail())).thenReturn(null);

        // return valid department and manager
        Department dept = new Department();
        dept.setDepartmentId(10L);
        when(departmentRepository.getDepartmentById(10L)).thenReturn(dept);

        Manager mgr = new Manager();
        mgr.setManagerId(20L);
        when(managerRepository.getManagerById(20L)).thenReturn(mgr);
        
     // emulate repository assigning an id when saving
        doAnswer(inv -> {
            Employee e = inv.getArgument(0);
            e.setEmployeeId(1L);
            return null;
        }).when(employeeRepository).addEmployee(any(Employee.class));

        // map saved entity to dto
        when(employeeMapper.mapToDto(any(Employee.class))).thenAnswer(inv -> {
            Employee e = inv.getArgument(0);
            EmployeeDto out = new EmployeeDto();
            out.setEmployeeId(e.getEmployeeId());
            out.setEmployeeName(e.getEmployeeName());
            out.setEmail(e.getEmail());
            out.setSalary(e.getSalary());
            out.setDepartmentId(e.getDepartment().getDepartmentId());
            out.setManagerId(e.getManager().getManagerId());
            return out;
        });

        EmployeeDto result = employeeService.addEmployee(dto);
        
        assertEquals(1L, result.getEmployeeId());
        assertEquals("John Doe", result.getEmployeeName());
        assertEquals("john.doe@example.com", result.getEmail());
        assertEquals(50000.0, result.getSalary());
        assertEquals(10L, result.getDepartmentId());
        assertEquals(20L, result.getManagerId());

        verify(employeeRepository).getEmployeeByEmail(dto.getEmail());
        verify(departmentRepository).getDepartmentById(10L);
        verify(managerRepository).getManagerById(20L);
        verify(employeeRepository).addEmployee(any(Employee.class));
        verify(employeeMapper).mapToDto(any(Employee.class));
    }
	
	@Test
	void addEmployee_duplicateEmail_throwsDuplicateResourceException() {
	    EmployeeDto dto = new EmployeeDto();
	    dto.setEmployeeName("John Doe");
	    dto.setEmail("john.doe@example.com");
	    dto.setSalary(50000.0);
	    dto.setDepartmentId(10L);
	    dto.setManagerId(20L);

	    Employee existing = new Employee();
	    existing.setEmployeeId(99L);

	    when(employeeRepository.getEmployeeByEmail(dto.getEmail())).thenReturn(existing);

	    assertThrows(com.employeemanagementsystem.Empsys.exception.DuplicateResourceException.class,
	        () -> employeeService.addEmployee(dto));

	    verify(employeeRepository).getEmployeeByEmail(dto.getEmail());
	}
	
	@Test
	void addEmployee_nullOrEmptyName_throwsBadRequestException() {
	    EmployeeDto dto1 = new EmployeeDto();
	    dto1.setEmployeeName(null);
	    dto1.setEmail("john.doe@example.com");
	    dto1.setSalary(50000.0);
	    dto1.setDepartmentId(10L);
	    dto1.setManagerId(20L);

	    when(employeeRepository.getEmployeeByEmail(dto1.getEmail())).thenReturn(null);
	    assertThrows(com.employeemanagementsystem.Empsys.exception.BadRequestException.class,
	        () -> employeeService.addEmployee(dto1));

	    EmployeeDto dto2 = new EmployeeDto();
	    dto2.setEmployeeName("");
	    dto2.setEmail("jane.doe@example.com");
	    dto2.setSalary(40000.0);
	    dto2.setDepartmentId(11L);
	    dto2.setManagerId(21L);

	    when(employeeRepository.getEmployeeByEmail(dto2.getEmail())).thenReturn(null);
	    assertThrows(com.employeemanagementsystem.Empsys.exception.BadRequestException.class,
	        () -> employeeService.addEmployee(dto2));
	}
	
	@Test
	void addEmployee_nullOrNegativeSalary_throwsBadRequestException() {
	    // null salary
	    EmployeeDto dto1 = new EmployeeDto();
	    dto1.setEmployeeName("John");
	    dto1.setEmail("john@example.com");
	    dto1.setSalary(null);
	    dto1.setDepartmentId(10L);
	    dto1.setManagerId(20L);

	    when(employeeRepository.getEmployeeByEmail(dto1.getEmail())).thenReturn(null);
	    assertThrows(com.employeemanagementsystem.Empsys.exception.BadRequestException.class,
	        () -> employeeService.addEmployee(dto1));
	    verify(employeeRepository).getEmployeeByEmail(dto1.getEmail());

	    // negative salary
	    EmployeeDto dto2 = new EmployeeDto();
	    dto2.setEmployeeName("Alice");
	    dto2.setEmail("alice@example.com");
	    dto2.setSalary(-10.0);
	    dto2.setDepartmentId(10L);
	    dto2.setManagerId(20L);
	    
	    when(employeeRepository.getEmployeeByEmail(dto2.getEmail())).thenReturn(null);
	    assertThrows(com.employeemanagementsystem.Empsys.exception.BadRequestException.class,
	        () -> employeeService.addEmployee(dto2));
	    verify(employeeRepository).getEmployeeByEmail(dto2.getEmail());
	}
	
	@Test
	void addEmployee_zeroSalary_throwsBadRequestException() {
	    EmployeeDto dto = new EmployeeDto();
	    dto.setEmployeeName("Bob");
	    dto.setEmail("bob@gmail.com");
	    dto.setSalary(0.0);
	    dto.setDepartmentId(10L);
	    dto.setManagerId(20L);

	    when(employeeRepository.getEmployeeByEmail(dto.getEmail())).thenReturn(null);
	    assertThrows(com.employeemanagementsystem.Empsys.exception.BadRequestException.class,
	        () -> employeeService.addEmployee(dto));
	    verify(employeeRepository).getEmployeeByEmail(dto.getEmail());
	}
    
	@Test
	void addEmployee_departmentNotFound_throwsResourceNotFoundException() {
	    EmployeeDto dto = new EmployeeDto();
	    dto.setEmployeeName("isha");
	    dto.setEmail("isha.com");
	    dto.setSalary(30000.0);
	    dto.setDepartmentId(999L);
	    dto.setManagerId(20L);

	    when(employeeRepository.getEmployeeByEmail(dto.getEmail())).thenReturn(null);
	    when(departmentRepository.getDepartmentById(dto.getDepartmentId())).thenReturn(null);

	    assertThrows(com.employeemanagementsystem.Empsys.exception.ResourceNotFoundException.class,
	        () -> employeeService.addEmployee(dto));
	    verify(departmentRepository).getDepartmentById(dto.getDepartmentId());
	}
	
	@Test
	void addEmployee_managerNotFound_throwsResourceNotFoundException() {
	    EmployeeDto dto = new EmployeeDto();
	    dto.setEmployeeName("jahnvi");
	    dto.setEmail("jahnvi@gmail.com");
	    dto.setSalary(35000.0);
	    dto.setDepartmentId(10L);
	    dto.setManagerId(999L);

	    when(employeeRepository.getEmployeeByEmail(dto.getEmail())).thenReturn(null);

	    Department dept = new Department();
	    dept.setDepartmentId(dto.getDepartmentId());
	    when(departmentRepository.getDepartmentById(dto.getDepartmentId())).thenReturn(dept);

	    when(managerRepository.getManagerById(dto.getManagerId())).thenReturn(null);

	    assertThrows(com.employeemanagementsystem.Empsys.exception.ResourceNotFoundException.class,
	        () -> employeeService.addEmployee(dto));
	    verify(managerRepository).getManagerById(dto.getManagerId());
	}
	
	
	//test case for get all 
	@Test
    void getAllEmployees_returnsMappedDtoList() {
        Employee e1 = new Employee();
        e1.setEmployeeId(1L);
        e1.setEmployeeName("Alice");
        e1.setEmail("alice@example.com");
        e1.setSalary(60000.0);

        Employee e2 = new Employee();
        e2.setEmployeeId(2L);
        e2.setEmployeeName("Bob");
        e2.setEmail("bob@example.com");
        e2.setSalary(50000.0);

        List<Employee> employees = Arrays.asList(e1, e2);

        EmployeeDto dto1 = new EmployeeDto();
        dto1.setEmployeeId(1L);
        dto1.setEmployeeName("Alice");
        dto1.setEmail("alice@example.com");
        dto1.setSalary(60000.0);

        EmployeeDto dto2 = new EmployeeDto();
        dto2.setEmployeeId(2L);
        dto2.setEmployeeName("Bob");
        dto2.setEmail("bob@example.com");
        dto2.setSalary(50000.0);
        
        when(employeeRepository.getAllEmployees()).thenReturn(employees);
        when(employeeMapper.mapToDto(e1)).thenReturn(dto1);
        when(employeeMapper.mapToDto(e2)).thenReturn(dto2);

        List<EmployeeDto> result = employeeService.getAllEmployees();

        assertEquals(2, result.size());
        assertEquals(dto1.getEmployeeId(), result.get(0).getEmployeeId());
        assertEquals(dto2.getEmployeeId(), result.get(1).getEmployeeId());

        verify(employeeRepository).getAllEmployees();
        verify(employeeMapper).mapToDto(e1);
        verify(employeeMapper).mapToDto(e2);
    }
	
	@Test
	void getEmployeeById_returnsMappedDto() {
	    Employee e = new Employee();
	    e.setEmployeeId(1L);
	    e.setEmployeeName("Charlie");
	    e.setEmail("charlie@example.com");
	    e.setSalary(70000.0);

	    Department dept = new Department();
	    dept.setDepartmentId(5L);
	    e.setDepartment(dept);

	    Manager mgr = new Manager();
	    mgr.setManagerId(6L);
	    e.setManager(mgr);

	    EmployeeDto dto = new EmployeeDto();
	    dto.setEmployeeId(1L);
	    dto.setEmployeeName("Charlie");
	    dto.setEmail("charlie@example.com");
	    dto.setSalary(70000.0);
	    dto.setDepartmentId(5L);
	    dto.setManagerId(6L);

	    when(employeeRepository.getEmployeeById(1L)).thenReturn(e);
	    when(employeeMapper.mapToDto(e)).thenReturn(dto);
	    
	    EmployeeDto result = employeeService.getEmployeeById(1L);

	    assertNotNull(result);
	    assertEquals(1L, result.getEmployeeId());
	    assertEquals("Charlie", result.getEmployeeName());
	    assertEquals("charlie@example.com", result.getEmail());
	    assertEquals(70000.0, result.getSalary());
	    assertEquals(5L, result.getDepartmentId());
	    assertEquals(6L, result.getManagerId());

	    verify(employeeRepository).getEmployeeById(1L);
	    verify(employeeMapper).mapToDto(e);
	}
	
	@Test
	void getEmployeeById_notFound_throwsResourceNotFoundException() {
	    when(employeeRepository.getEmployeeById(99L)).thenReturn(null);

	    assertThrows(com.employeemanagementsystem.Empsys.exception.ResourceNotFoundException.class,
	        () -> employeeService.getEmployeeById(99L));

	    verify(employeeRepository).getEmployeeById(99L);
	    verify(employeeMapper, times(0)).mapToDto(any(Employee.class));
	}
	
	@Test
	void deleteEmployeeById_whenEmployeeExists_deletesAndVerifies() {
	    Employee existing = new Employee();
	    when(employeeRepository.getEmployeeById(1L)).thenReturn(existing);

	    employeeService.deleteEmployeeById(1L);

	    verify(employeeRepository).getEmployeeById(1L);
	    verify(employeeRepository).deleteEmployeeById(1L);
	}

	
	@Test
	void deleteEmployeeById_whenEmployeeNotFound_throwsResourceNotFoundException() {
	    // Arrange
	    when(employeeRepository.getEmployeeById(2L)).thenReturn(null);

	    // Act & Assert
	    ResourceNotFoundException ex = assertThrows(ResourceNotFoundException.class,
	            () -> employeeService.deleteEmployeeById(2L));
	    
	    assertTrue(ex.getMessage().contains("Employee not found"));

	    verify(employeeRepository).getEmployeeById(2L);
	    verify(employeeRepository, never()).deleteEmployeeById(2L);
	    
	}
	
	@Test
	void updateEmployee_notFound_throwsResourceNotFoundException() {
		when(employeeRepository.getEmployeeById(1L)).thenReturn(null);

		ResourceNotFoundException ex = assertThrows(ResourceNotFoundException.class,
				() -> employeeService.updateEmployee(1L, employeeDto));
		assertTrue(ex.getMessage().contains("Employee not found"));
	}

	@Test
	void updateEmployee_invalidName_throwsBadRequestException() {
		when(employeeRepository.getEmployeeById(1L)).thenReturn(employee);

		employeeDto.setEmployeeName("");
		BadRequestException ex = assertThrows(BadRequestException.class,
				() -> employeeService.updateEmployee(1L, employeeDto));
		assertTrue(ex.getMessage().contains("Employee name cannot be null or empty"));
	}
	
	@Test
	void updateEmployee_negativeSalary_throwsBadRequestException() {
		when(employeeRepository.getEmployeeById(1L)).thenReturn(employee);

		employeeDto.setSalary(-5.0);
		BadRequestException ex = assertThrows(BadRequestException.class,
				() -> employeeService.updateEmployee(1L, employeeDto));
		assertTrue(ex.getMessage().contains("Salary cannot be negative"));
	}

	@Test
	void updateEmployee_invalidEmailFormat_throwsBadRequestException() {
		when(employeeRepository.getEmployeeById(1L)).thenReturn(employee);

		employeeDto.setEmail("invalid-email");
		BadRequestException ex = assertThrows(BadRequestException.class,
				() -> employeeService.updateEmployee(1L, employeeDto));
		assertTrue(ex.getMessage().contains("Invalid email format"));
	}
	
	 @Test
	    void updateEmployee_duplicateEmail_throwsDuplicateResourceException() {
	        when(employeeRepository.getEmployeeById(1L)).thenReturn(employee);

	        Employee other = new Employee();
	        other.setEmployeeId(2L);
	        other.setEmail(employeeDto.getEmail());

	        when(employeeRepository.getAllEmployees()).thenReturn(List.of(employee, other));

	        DuplicateResourceException ex = assertThrows(DuplicateResourceException.class,
	                () -> employeeService.updateEmployee(1L, employeeDto));
	        assertTrue(ex.getMessage().contains("Employee email already exists"));
	    }

	    @Test
	    void updateEmployee_departmentNotFound_throwsResourceNotFoundException() {
	        when(employeeRepository.getEmployeeById(1L)).thenReturn(employee);
	        when(employeeRepository.getAllEmployees()).thenReturn(List.of(employee)); // no duplicate
	        when(departmentRepository.getDepartmentById(employeeDto.getDepartmentId())).thenReturn(null);

	        ResourceNotFoundException ex = assertThrows(ResourceNotFoundException.class,
	                () -> employeeService.updateEmployee(1L, employeeDto));
	        assertTrue(ex.getMessage().contains("Department not found"));
	    }
	    
	    @Test
	    void updateEmployee_managerNotFound_throwsResourceNotFoundException() {
	        when(employeeRepository.getEmployeeById(1L)).thenReturn(employee);
	        when(employeeRepository.getAllEmployees()).thenReturn(List.of(employee));
	        
	        Department dept = new Department();
	        
	        dept.setDepartmentId(employeeDto.getDepartmentId());
	        when(departmentRepository.getDepartmentById(employeeDto.getDepartmentId())).thenReturn(dept);
	        when(managerRepository.getManagerById(employeeDto.getManagerId())).thenReturn(null);

	        ResourceNotFoundException ex = assertThrows(ResourceNotFoundException.class,
	                () -> employeeService.updateEmployee(1L, employeeDto));
	        assertTrue(ex.getMessage().contains("Manager not found"));
	    }
	    
	    @Test
	    void updateEmployee_success_updatesAndReturnsDto() {
	        when(employeeRepository.getEmployeeById(1L)).thenReturn(employee);
	        when(employeeRepository.getAllEmployees()).thenReturn(List.of(employee)); // same id only
	        
	        Department dept = new Department();
	        dept.setDepartmentId(employeeDto.getDepartmentId());
	        when(departmentRepository.getDepartmentById(employeeDto.getDepartmentId())).thenReturn(dept);
	        
	        Manager mgr = new Manager();
	        mgr.setManagerId(employeeDto.getManagerId());
	        when(managerRepository.getManagerById(employeeDto.getManagerId())).thenReturn(mgr);

	        EmployeeDto mappedDto = new EmployeeDto();
	        mappedDto.setEmployeeName(employeeDto.getEmployeeName());
	        when(employeeMapper.mapToDto(any(Employee.class))).thenReturn(mappedDto);

	        EmployeeDto result = employeeService.updateEmployee(1L, employeeDto);

	        assertNotNull(result);
	        assertEquals(employeeDto.getEmployeeName(), result.getEmployeeName());

	        ArgumentCaptor<Employee> captor = ArgumentCaptor.forClass(Employee.class);
	        verify(employeeRepository, times(1)).updateEmployee(captor.capture());
	        Employee updated = captor.getValue();
	        
	        assertEquals(employeeDto.getEmployeeName(), updated.getEmployeeName());
	        assertEquals(employeeDto.getEmail(), updated.getEmail());
	        assertEquals(employeeDto.getSalary(), updated.getSalary());
	        assertEquals(dept, updated.getDepartment());
	        assertEquals(mgr, updated.getManager());

	        verify(employeeMapper, times(1)).mapToDto(updated);
	    }
	    
	    @Test
	    void updateEmployee_zeroSalary_throwsBadRequestException() {
	        when(employeeRepository.getEmployeeById(1L)).thenReturn(employee);

	        employeeDto.setSalary(0.0);
	        BadRequestException ex = assertThrows(BadRequestException.class,
	                () -> employeeService.updateEmployee(1L, employeeDto));
	        assertTrue(ex.getMessage().toLowerCase().contains("salary"));

	        verify(employeeRepository).getEmployeeById(1L);
	    }

}
