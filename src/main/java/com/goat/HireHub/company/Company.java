package com.goat.HireHub.company;

import com.goat.HireHub.company.membership.CompanyMembership;
import com.goat.HireHub.job.Job;
import jakarta.persistence.*;

import java.util.List;

@Entity
@Table(name="companies")
public class Company {

     @Id
     @GeneratedValue(strategy = GenerationType.SEQUENCE,generator = "companies_seq")
     @SequenceGenerator(
             name = "companies_seq_gen",
             sequenceName = "companies_seq",
             allocationSize = 50
     )
     @Column(name="company_id")
     private Long id;
     @Column(name="company_name",nullable = false)
     private String name;
     @Column(name="tagline")
     private String tagline;
     @Column(name="location",nullable = false)
     private String location;
     @Enumerated(EnumType.STRING)
     @Column(name="industry",nullable = false)
     private Industry industry;
     @Column(name="company_description",nullable = false)
     private String description;
     @Column(name = "open_jobs_count", insertable = false, updatable = false)
     private int openJobsCount;
     @Column(name="employees_count",insertable = false,updatable = false)
     private int employeesCount;
     @OneToMany(mappedBy = "company",cascade = CascadeType.ALL, orphanRemoval =true)
     private List<Job> jobs;
     @OneToMany(mappedBy = "company", cascade = CascadeType.ALL, orphanRemoval = true)
     private List<CompanyMembership> memberships;

     public Company(){}

     public Company(String name,Industry industry,String location,String description){
           this.description=description;
           this.industry=industry;
           this.location=location;
           this.name=name;
     }

     public Long getId() {
          return id;
     }

     public void setId(Long id) {
          this.id = id;
     }

     public String getName() {
          return name;
     }

     public void setName(String name) {
          this.name = name;
     }
     public String getTagline(){
          return this.tagline;
     }
     public void setTagline(String tagline){
           this.tagline=tagline;
     }

     public Industry getIndustry(){
           return this.industry;
     }

     public void setIndustry(Industry industry){
            this.industry=industry;
     }

     public String getLocation(){
           return this.location;
     }
     public void setLocation(String location){
          this.location=location;
     }
     public String getDescription() {
          return description;
     }

     public int getOpenJobsCount(){
          return this.openJobsCount;
     }

     public void setDescription(String description) {
          this.description = description;
     }

     public int getEmployeesCount(){
           return this.employeesCount;
     }

     public List<Job> getJobs() {
          return jobs;
     }

     public void setJobs(List<Job> jobs) {
          this.jobs = jobs;
     }
}
