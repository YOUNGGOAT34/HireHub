package com.goat.HireHub.company;

import com.goat.HireHub.company.dto.*;
import com.goat.HireHub.company.membership.dto.CompanyMemberResponse;
import com.goat.HireHub.company.membership.dto.MemberInviteRequest;
import com.goat.HireHub.company.membership.dto.MembershipPatchRequest;
import com.goat.HireHub.exception.BadRequestException;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;
import org.springframework.data.domain.*;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.Set;

@RestController
@RequestMapping("/companies")
@Validated
public class CompanyController {
     private final CompanyService companyService;
     public CompanyController(CompanyService companyService){

         this.companyService=companyService;
     }

     @GetMapping
     public ResponseEntity<Slice<CompanyResponseSummary>> getAllCompanies(
             @RequestParam(defaultValue = "0") @PositiveOrZero(message = "Page must be 0 or greater")
             int page,
             @RequestParam(defaultValue = "10") @Positive(message = "Size must be at least 1")
             @Max(value = 100, message = "Size must not exceed 100")int size,
             @RequestParam(defaultValue = "id") String sortBy, @RequestParam (defaultValue = "desc") String direction){
         validateSortField(sortBy);
         Sort.Direction sortDirection= Sort.Direction.fromString(direction);
         Sort sort=Sort.by(sortDirection,sortBy);
         if(!sortBy.equals("id")){
              sort=sort.and(Sort.by("id"));
         }
         Pageable pageable=PageRequest.of(page,size,sort);
         return ResponseEntity.ok(companyService.getAllCompanies(pageable));
     }

     @GetMapping("/search")
     public ResponseEntity<Slice<CompanyResponseSummary>> searchCompany(@RequestParam(defaultValue = "0") @PositiveOrZero(message="Page must be 0 or greater")int page,
                                                                @RequestParam(defaultValue = "10")
                                                                @Max(value=50,message = "size cannot exceed 50")
                                                                @Positive(message = "Size must be at least 1")int size,
                                                                @RequestParam(defaultValue = "id") String sortBy,
                                                                @RequestParam(required = false) String name,
                                                                @RequestParam(required=false) Industry industry,
                                                                @RequestParam(required=false)String location,
                                                                @RequestParam (defaultValue = "desc") String direction){
         validateSortField(sortBy);
         Sort.Direction sortDirection= validateSortDirection(direction);
         Sort sort=Sort.by(sortDirection,sortBy);
         if(!sortBy.equals("id")){
              sort=sort.and(Sort.by("id"));
         }
         Pageable pageable=PageRequest.of(page,size,sort);
         return ResponseEntity.ok(companyService.searchCompany(name,industry,location,pageable));
     }

     @GetMapping("/{id}")
     public ResponseEntity<CompanyResponseSummary> getCompanyById(@PathVariable @Positive(message="Id must be greater than zero") Long id){
         return ResponseEntity.ok(companyService.getCompanyById(id));
     }

     @GetMapping("/{id}/members")
     public ResponseEntity<Slice<CompanyMemberResponse>> getAllMembers(@PathVariable @Positive(message = "company id must be greater than 0") Long id){
           Pageable pageable=PageRequest.of(0,10);
           return ResponseEntity.ok(companyService.getMembers(id,pageable));
     }

     @PostMapping
    public ResponseEntity<CompanyResponse> addCompany(@Valid @RequestBody CompanyRequest company){
          return ResponseEntity.status(HttpStatus.CREATED).body(companyService.addCompany(company));
     }

     @PostMapping("/{id}/members")
     public ResponseEntity<CompanyMemberResponse> addMember(
             @PathVariable @Positive(message ="company id has to be greater than zero")Long id,
             @Valid @RequestBody MemberInviteRequest request){

          return ResponseEntity.status(HttpStatus.CREATED).body(companyService.addMember(id,request.email(),request.role()));
     }
     @DeleteMapping("/{id}")
     public ResponseEntity<Void> deleteCompany(@PathVariable @Positive(message="Id must be greater than zero") Long id){
              companyService.deleteById(id);
              return ResponseEntity.noContent().build();
     }

     @PatchMapping("/members")
     public ResponseEntity<Void> changeMemberRole(
             @Valid @RequestBody MembershipPatchRequest request
             ){
           companyService.changeRoleById(request.userId(),
                   request.companyId(),
                   request.role());
           return ResponseEntity.noContent().build();
     }

     @DeleteMapping("/{companyId}/members/{userId}")
     public  ResponseEntity<Void> deleteCompanyMember(
             @PathVariable @Positive(message = "user id must be greater than zero")
             Long userId,
             @PathVariable @Positive(message="company id must be greater than zero")
             Long companyId
     ){
         companyService.deleteMemberById(userId,companyId);
         return ResponseEntity.noContent().build();

     }

     @PutMapping("/{id}")
    public ResponseEntity<Void> updateCompany(@PathVariable @Positive(message="Id must be greater than zero") Long id,@Valid @RequestBody CompanyRequest updatedCompany){
              companyService.updateCompany(id,updatedCompany);
              return ResponseEntity.noContent().build();

     }

     @PatchMapping("/{id}")
     public ResponseEntity<Void> patchCompany(@PathVariable("id") @Positive(message="Id must be greater than zero")
                                                   Long companyId,@Valid @RequestBody CompanyPatchRequest updatedCompany){
             companyService.patchCompany(companyId,updatedCompany);
             return ResponseEntity.noContent().build();
     }

     private void validateSortField(String fieldName){
         Set<String> allowedSortFields=Set.of("name","id");
         if (!allowedSortFields.contains(fieldName)) {
             throw new BadRequestException(
                     "Invalid sort field: " + fieldName
             );
         }
     }

     private Sort.Direction validateSortDirection(String direction){
         Set<String> allowedSortFields=Set.of("desc","asc");
         if (!allowedSortFields.contains(direction.toLowerCase())) {
             throw new BadRequestException(
                     "Invalid sort direction: " + direction
             );
         }
         return Sort.Direction.fromString(direction);
     }

}
