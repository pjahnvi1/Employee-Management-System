package com.employeemanagementsystem.Empsys.repository;

import static org.springframework.test.web.client.match.MockRestRequestMatchers.queryParam;

import java.sql.PreparedStatement;
import java.sql.Statement;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import com.employeemanagementsystem.Empsys.RowMapper.DepartmentRowMapper;
import com.employeemanagementsystem.Empsys.entities.Department;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;


@Repository

public class DepartmentRepository {

	@Autowired
	private  JdbcTemplate jdbcTemplate;
	
	@Autowired
	private  DepartmentRowMapper departmentRowMapper;
	
	
	public Department addDepartment(Department department) {
		String sql = """
				INSERT INTO departments (department_name)
				VALUES (?)
			""";
		
		// Use KeyHolder to retrieve the generated department_id
		KeyHolder keyHolder = new GeneratedKeyHolder();
		jdbcTemplate.update(connection -> {
			PreparedStatement ps = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
			ps.setString(1, department.getDepartmentName());
			return ps;
		}, keyHolder);
		department.setDepartmentId(keyHolder.getKey().longValue());
		
		return department;
	}
	
//	//custom query to add department1
//	public int addDepartment(Department department) {
//		String sql = """
//				INSERT INTO departments (department_name)
//				VALUES (?)
//				""";
//		return jdbcTemplate.update(sql, department.getDepartmentName());
//	}
	
	
	//custom query department by id
	public Department getDepartmentById(Long departmentId) {
		String sql = """
				SELECT *
				FROM departments
				WHERE department_id = ?
				""";
		return jdbcTemplate.queryForObject(sql, departmentRowMapper, departmentId);
	}
	
	//custom query to get all departments
	public List<Department> getAllDepartments() {
		String sql = """
				SELECT *
				FROM departments
				""";
		return jdbcTemplate.query(sql,departmentRowMapper);
	}
	
	//custom query to update department
	public int updateDepartment(Long departmentId,Department department) {
		String sql = """
				UPDATE departments
				SET department_name = ?
				WHERE department_id = ?
				""";
		return jdbcTemplate.update(sql, department.getDepartmentName(), department.getDepartmentId());
	}
	
	//custom query to delete department
	public int deleteDepartment(Long departmentId) {
		String sql = """
				DELETE FROM departments
				WHERE department_id = ?
				""";
		return jdbcTemplate.update(sql, departmentId);
	}

}
