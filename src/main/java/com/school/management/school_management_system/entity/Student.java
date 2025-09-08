package com.school.management.school_management_system.entity;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

@JsonIgnoreProperties({"hibernateLazyInitializer", "handler","student"})
@Entity
@Getter
@Setter
@ToString(callSuper = true)
@NoArgsConstructor
public class Student extends User {
    private String firstName;
    private String lastName;
    private Integer age;
    private String department;
}