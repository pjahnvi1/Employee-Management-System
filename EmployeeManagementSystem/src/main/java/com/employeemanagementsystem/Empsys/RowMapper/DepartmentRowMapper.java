package com.employeemanagementsystem.Empsys.RowMapper;

import java.sql.ResultSet;
import java.sql.SQLException;

import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Component;

import com.employeemanagementsystem.Empsys.entities.Department;

@Component
public class DepartmentRowMapper implements RowMapper<Department> {
	
	@Override
	//ResultSet --> Entity
		public Department mapRow(ResultSet rs, int rowNum) throws SQLException {
			Department department = new Department();
			department.setDepartmentId(rs.getLong("department_id"));
			department.setDepartmentName(rs.getString("department_name"));
			return department;
		}
}
