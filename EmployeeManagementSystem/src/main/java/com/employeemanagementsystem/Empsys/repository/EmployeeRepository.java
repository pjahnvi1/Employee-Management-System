package com.employeemanagementsystem.Empsys.repository;

import java.sql.PreparedStatement;
import java.sql.Statement;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;

import com.employeemanagementsystem.Empsys.RowMapper.EmployeeRowMapper;
import com.employeemanagementsystem.Empsys.entities.Department;
import com.employeemanagementsystem.Empsys.entities.Employee;
import com.employeemanagementsystem.Empsys.entities.Manager;


@Repository

public class EmployeeRepository {
	
	@Autowired
	private  JdbcTemplate jdbcTemplate;
	
	@Autowired
	private  EmployeeRowMapper employeeRowMapper;
	
	//custom query to add employee
	
	//custom query to add employee
		public Employee addEmployee(Employee employee) {
			String sql = """
					INSERT INTO employees 
					(
					employee_name, 
					email,
					salary,
					department_id, 
					manager_id
					)
					VALUES (?, ?, ?, ?, ?)
					""";
				// Use KeyHolder to retrieve the generated manager_id
				KeyHolder keyHolder = new GeneratedKeyHolder();
				jdbcTemplate.update(connection -> {
					PreparedStatement ps = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
					ps.setString(1, employee.getEmployeeName());
					ps.setString(2, employee.getEmail());
					ps.setDouble(3, employee.getSalary());
					ps.setLong(4, employee.getDepartment().getDepartmentId());
					ps.setLong(5, employee.getManager().getManagerId());
					return ps;
				}, keyHolder);
				employee.setEmployeeId(keyHolder.getKey().longValue());
				
				return employee;
		}
		
	
	//custom query to get employee by id
	public Employee getEmployeeById(Long employeeId) {
	String sql = """
			SELECT
				e.employee_id,
				e.employee_name,
				e.email,
				e.salary,
				
				d.department_id,
				d.department_name,
				
				m.manager_id,
				m.manager_name
				
				FROM employees e
				
				LEFT JOIN departments d ON e.department_id = d.department_id
				
				LEFT JOIN managers m ON e.manager_id = m.manager_id
				
				WHERE e.employee_id = ?
				""";
	
	return jdbcTemplate.queryForObject(sql,
			employeeRowMapper, 
			employeeId);
			
	}	
	
	//custom query to get all employees
	public List<Employee> getAllEmployees() {
		String sql = """
				SELECT
				e.employee_id,
				e.employee_name,
				e.email,
				e.salary,
				
				d.department_id,
				d.department_name,
				
				m.manager_id,
				m.manager_name
				
				FROM employees e
				
				LEFT JOIN departments d ON e.department_id = d.department_id
				
				LEFT JOIN managers m ON e.manager_id = m.manager_id
				""";
		
		return jdbcTemplate.query(sql, employeeRowMapper);
		
	}
	
	//custom query to update employee
	public int updateEmployee(Employee employee) {
		String sql = """
				UPDATE employees
				SET employee_name = ?, email = ?, salary = ?, department_id = ?, manager_id = ?
				WHERE employee_id = ?
				""";
		return jdbcTemplate.update(sql, 
				employee.getEmployeeName(), 
				employee.getEmail(), 
				employee.getSalary(),
				employee.getDepartment().getDepartmentId(), 
				employee.getManager().getManagerId(),
				employee.getEmployeeId());
	}
	
	//custom query to delete employee by id
	public int deleteEmployeeById(Long employeeId) {
		String sql = """
				DELETE FROM employees
				WHERE employee_id = ?
				""";
		return jdbcTemplate.update(sql, employeeId);
	}
	
	//writting to check same email exists or not
	//check email exists
	public boolean emailExists(String email) {
		String sql = """
				SELECT COUNT(*)
				FROM employees
				WHERE email = ?
				""";
		Integer count = jdbcTemplate.queryForObject(sql, Integer.class, email);
		return count != null && count > 0;
	}
	
	//check email exists for other employee during update
	public boolean emailExistsForOtherEmployee(String email, Long employeeId) {
		String sql = """
				SELECT COUNT(*)
				FROM employees
				WHERE email = ? AND employee_id != ?
				""";
		Integer count = jdbcTemplate.queryForObject(sql, Integer.class, email, employeeId);
		return count != null && count > 0;
	}
	
	//get employee by email
	public  Employee getEmployeeByEmail(String email) {
		String sql ="""
				SELECT * FROM employees WHERE email = ?
				""";
		List<Employee> employees = jdbcTemplate.query(sql, employeeRowMapper, email);
		
		return employees.isEmpty() ? null : employees.get(0);
		
	}

}
