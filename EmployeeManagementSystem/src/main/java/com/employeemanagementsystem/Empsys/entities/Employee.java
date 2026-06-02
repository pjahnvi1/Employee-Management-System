package com.employeemanagementsystem.Empsys.entities;

import java.util.List;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

@Entity
@Table(name = "employees")
@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
@ToString
public class Employee {
	
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long employeeId;
	
	private String employeeName;
	
	private String email;
	
	private Double salary;
	
	//many employee -> one department
	@ManyToOne
	@JoinColumn(name = "department_id")
	private Department department;
	
	//many employee -> one manager
	@ManyToOne
	@JoinColumn(name = "manager_id")
	private Manager manager;
	
	//one employee -> Many Leaves
	@OneToMany(mappedBy = "employee")
	private List<LeaveRequest> leaveRequests;
	

}
