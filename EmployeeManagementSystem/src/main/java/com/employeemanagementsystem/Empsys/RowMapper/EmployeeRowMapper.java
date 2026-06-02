package com.employeemanagementsystem.Empsys.RowMapper;

import java.sql.ResultSet;
import java.sql.SQLException;

import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Component;

import com.employeemanagementsystem.Empsys.entities.Department;
import com.employeemanagementsystem.Empsys.entities.Employee;
import com.employeemanagementsystem.Empsys.entities.Manager;

@Component
public class EmployeeRowMapper implements RowMapper<Employee> {
	
	
	@Override
	//ResultSet --> Entity
		public Employee mapRow(ResultSet rs, int rowNum) throws SQLException{
			
			Employee employee = new Employee();
			employee.setEmployeeId(rs.getLong("employee_id"));
			employee.setEmployeeName(rs.getString("employee_name"));
			employee.setEmail(rs.getString("email"));
			employee.setSalary(rs.getDouble("salary"));
			
			//try-catch block to handle potential SQL exceptions when mapping department 
			try {
				Long departmentId = rs.getLong("department_id");
				if (departmentId != null) {
					Department department = new Department();
					department.setDepartmentId(departmentId);
				
				//department name may come sometime in JSON queries
				try {
					department.setDepartmentName(rs.getString("department_name"));
				}
				catch (SQLException e) {
					//ignore
				}
					employee.setDepartment(department);
				}
			}catch (SQLException e) {
				//ignore
			}
			
			//try-catch block to handle potential SQL exceptions when mapping manager
			try {
				Long managerId = rs.getLong("manager_id");
				if (managerId != 0) {
					Manager manager = new Manager();
					manager.setManagerId(managerId);
					
					//manager name may come sometime in JSON queries
					try {
						manager.setManagerName(rs.getString("manager_name"));
					}
					catch (SQLException e) {
						//ignore
					}
					employee.setManager(manager);
				}
			
			 }catch (SQLException e) {
				 //ignore
			 }
			return employee;
		}

	
	

}
