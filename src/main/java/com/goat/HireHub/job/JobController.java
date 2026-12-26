package com.goat.HireHub.job;


import com.goat.HireHub.exception.BadRequestException;
import com.goat.HireHub.job.dto.*;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;
import org.springframework.data.domain.*;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import java.math.BigDecimal;
import java.util.Set;


@RestController
@Validated
@RequestMapping("/jobs")
public class JobController {

    private final JobService jobService;


    public JobController(JobService service) {
        this.jobService = service;

    }

    /*
      Get all  jobs
    */
    @GetMapping

      public ResponseEntity<Slice<JobResponseSummary>> getAll(@RequestParam(defaultValue = "0") @PositiveOrZero(message="Page must be 0 or greater")int page,
                                                              @RequestParam(defaultValue = "10") @Max(value=50,message="size cannot exceed 50") @Positive(message="Size must be greater than zero") int size,
                                                              @RequestParam(defaultValue = "desc")String direction,
                                                              @RequestParam(defaultValue = "salary")String sortBy
                                                      ){
        validateSortField(sortBy);
        Sort.Direction sortDirection=validateSortDirection(direction.toLowerCase());
        Pageable pageable=PageRequest.of(page,size, Sort.by(sortDirection,sortBy).and(Sort.by(sortDirection,"id")));
        return ResponseEntity.ok(jobService.getAll(pageable));
      }



      //get a job by an id
      @GetMapping("/{id}")
      public ResponseEntity<JobDetailResponse> getById(@PathVariable Long id){
            return ResponseEntity.ok(jobService.getById(id));
      }

      //search
    @GetMapping("/search")
    public Slice<JobResponseSummary> searchJobs(@RequestParam(required = false) String title,
                                           @RequestParam(defaultValue = "0") @PositiveOrZero(message = "page must be positive") int page,
                                           @RequestParam(defaultValue = "10") @Max(value=50,message = "size cannot exceed 50") @Positive(message = "size must be greater than zero") int size,
                                           @RequestParam(defaultValue = "salary")String sortBy,
                                           @RequestParam(required = false) @PositiveOrZero(message = "minimum salary must be positive") BigDecimal minSalary,
                                           @RequestParam(required=false) @PositiveOrZero(message = "maximum salary must be positive") BigDecimal maxSalary,
                                           @RequestParam(required = false) String companyName,
                                           @RequestParam(required = false) String location,
                                           @RequestParam(required=false,defaultValue = "ANY_TIME")DatePosted datePosted,
                                           @RequestParam(required = false) Set<WorkplaceType> workplaceType,
                                           @RequestParam(required = false)Set<ExperienceLevel> experienceLevel,
                                           @RequestParam(required = false)Set<EmploymentType> employmentType,
                                           @RequestParam(required = false) @Positive(message = "company id must be greater than zero")
                                            Long companyId,
                                           @RequestParam(defaultValue = "desc")String direction
    ){
        validateSortField(sortBy);
        if (minSalary != null && maxSalary != null && minSalary.compareTo(maxSalary) > 0){
            throw new BadRequestException(
                    "minimum salary cannot be greater than maximum salary"
            );
        }
          Sort.Direction sortDirection=validateSortDirection(direction.toLowerCase());
          Pageable pageable=PageRequest.of(page,size, Sort.by(sortDirection,sortBy).and(Sort.by(sortDirection,"id")));
          return jobService.searchJobs(title,minSalary,maxSalary,companyName,location,datePosted,companyId, workplaceType,experienceLevel,employmentType,pageable);
    }
      @PostMapping
     public ResponseEntity<JobResponse> addJob(@Valid @RequestBody JobRequest job){
        return ResponseEntity.status(HttpStatus.CREATED).body(jobService.addJob(job));
      }
      @DeleteMapping("/{id}")
      public ResponseEntity<Void> deleteJob(@PathVariable Long id){
          jobService.deleteById(id);
          return ResponseEntity.noContent().build();
      }

      @PutMapping("/{id}")
    public ResponseEntity<Void> updateJob(@PathVariable Long id,@Valid @RequestBody JobUpdateRequest updatedJob){
        jobService.updateJob(id, updatedJob);
        return ResponseEntity.noContent().build();
      }

      @PatchMapping("/{id}")
      public ResponseEntity<Void> patchJob(@PathVariable Long id,@Valid @RequestBody JobPatchRequest updatedJob) {
          jobService.patchJob(id, updatedJob);
          return ResponseEntity.noContent().build();
      }

    private void validateSortField(String fieldName){
        Set<String> allowedSortFields = Set.of(
                "title",
                "salary"
        );
        if (!allowedSortFields.contains(fieldName)) {
            throw new BadRequestException(
                    "Invalid sort field: " + fieldName
            );
        }
    }

    private Sort.Direction validateSortDirection(String direction){
        Set<String> validDirections=Set.of("desc","asc");
        if(!validDirections.contains(direction)){
            throw new BadRequestException(
                    "Invalid sort direction: " + direction
            );
        }
        return Sort.Direction.fromString(direction);
    }
}
