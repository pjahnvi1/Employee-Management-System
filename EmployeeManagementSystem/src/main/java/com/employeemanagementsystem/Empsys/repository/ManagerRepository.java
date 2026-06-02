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
import com.employeemanagementsystem.Empsys.RowMapper.ManagerRowMapper;
import com.employeemanagementsystem.Empsys.entities.Employee;
import com.employeemanagementsystem.Empsys.entities.Manager;


@Repository

public class ManagerRepository {
	
	@Autowired
	private  JdbcTemplate jdbcTemplate;
	
	@Autowired
	private  ManagerRowMapper managerRowMapper;
	
	@Autowired
	private  EmployeeRowMapper employeeRowMapper;
	
	public Manager addManager (Manager manager){
		String sql = """
				INSERT INTO managers 
				(
				manager_name, 
				email
				)
				VALUES (?, ?)
				""";
		// Use KeyHolder to retrieve the generated manager_id
		KeyHolder keyHolder = new GeneratedKeyHolder();
		jdbcTemplate.update(connection -> {
			PreparedStatement ps = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
			ps.setString(1, manager.getManagerName());
			ps.setString(2, manager.getEmail());
			
			return ps;
		}, keyHolder);
		manager.setManagerId(keyHolder.getKey().longValue());
		
		return manager;
	}
		
	
	//custom query to get manager by id
	public Manager getManagerById(Long managerId) {
		String sql = """
				SELECT *
				FROM managers
				WHERE manager_id = ?
				""";
		return jdbcTemplate.queryForObject(sql, managerRowMapper, managerId);
	}
	
	//custom query to get ALL managers
	public List<Manager> getAllManagers(){
		String sql = """
				SELECT *
				FROM managers
				""";
				return jdbcTemplate.query(sql, managerRowMapper);
		
	}
	
	//cutom query to update manager
	public int updateManager(Long managerId , Manager manager) {
		String sql = """
				UPDATE managers
				SET manager_name = ?, email = ?
				WHERE manager_id = ?
				""";
		return jdbcTemplate.update(sql, 
				manager.getManagerName(), 
				manager.getEmail(), 
				manager.getManagerId());
	}
	
	//custom query to delete manager by id
	public int deleteManagerById(Long managerId) {
		String sql = """
				DELETE FROM managers
				WHERE manager_id = ?
				""";
		return jdbcTemplate.update(sql, managerId);
	}
	
	//get employees under a manager
	public List<Employee> getEmployeesUnderManager(Long managerId){
		String sql = """
				SELECT *
				FROM employees
				WHERE manager_id = ?
				
				""";
		return jdbcTemplate.query(sql, employeeRowMapper, managerId);
	}
	
	//delete Employees under a manager
	public int deleteEmployeesUnderManager(Long managerId, Long employeeId) {
		String sql = """
				UPDATE employees
				SET manager_id = NULL
				WHERE manager_id = ?
				AND employee_id = ?
				""";
		return jdbcTemplate.update(sql,managerId,employeeId);
	}
	
	//get manager by email
	public Manager getManagerByEmail(String email) {
		String sql = """
				SELECT *
				FROM managers
				WHERE email = ?
				""";
		List<Manager> managers = jdbcTemplate.query(sql, managerRowMapper, email);
		return managers.isEmpty() ? null : managers.get(0);
	}
	
	//assign employee to manager
	public int assignEmployeeToManager(Long managerId, Long employeeId) {
		String sql = """
				UPDATE employees
				SET manager_id = ?
				WHERE employee_id = ?
				""";
		return jdbcTemplate.update(sql, managerId, employeeId);
	}
}
