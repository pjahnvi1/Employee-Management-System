package com.employeemanagementsystem.Empsys.RowMapper;

import java.sql.ResultSet;

import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Component;

import com.employeemanagementsystem.Empsys.entities.Manager;

@Component
public class ManagerRowMapper implements RowMapper<Manager> {

	@Override
	//ResultSet --> Entity
		public Manager mapRow(ResultSet rs , int rowNum) throws java.sql.SQLException {
			Manager manager = new Manager();
			manager.setManagerId(rs.getLong("manager_id"));
			manager.setManagerName(rs.getString("manager_name"));
			manager.setEmail(rs.getString("email"));
			return manager;
		}

}
