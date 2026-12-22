package com.goat.HireHub.user;


import com.goat.HireHub.exception.BadRequestException;
import com.goat.HireHub.security.dto.AuthenticatedUser;
import com.goat.HireHub.security.SecurityUtils;
import com.goat.HireHub.user.dto.*;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;
import org.springframework.data.domain.*;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import java.util.Set;

@RestController
@RequestMapping("/users")
@Validated
public class UserController {
      private final UserService userService;
      private final SecurityUtils securityUtils;

      public UserController(UserService userService,SecurityUtils securityUtils)
      {
           this.userService=userService;
           this.securityUtils=securityUtils;

      }

      @GetMapping
      public ResponseEntity<Slice<UserSummary>> getUsers(
              @RequestParam(defaultValue = "0") @PositiveOrZero(message = "Page number has to be zero or greater") int page,
              @RequestParam(defaultValue = "10") @Positive(message = "Page size must greater than zero") int size,
              @RequestParam(defaultValue = "id")String sortBy,
              @RequestParam(defaultValue = "desc") String direction){

          validateSortingField(sortBy);
          Sort.Direction sortDirection=validateSortDirection(direction);
          Sort sort=Sort.by(sortDirection,sortBy);
          if(!sortBy.equals("id")){
               sort=sort.and(Sort.by("id"));
          }
          Pageable pageable= PageRequest.of(page,
                  size,sort);
          return ResponseEntity.ok(userService.getAllUsers(pageable));
      }

      @GetMapping ("/{id}")
      public ResponseEntity<UserResponse> getUserById(@PathVariable @Positive(message="Id must be greater than zero") Long id){
           return ResponseEntity.ok(userService.getUserById(id));
      }

      @GetMapping("/search")
      public ResponseEntity<Slice<UserSummary>> searchUsers(@RequestParam(required = false) String firstName,
                                                  @RequestParam(required = false) String lastName,
                                                  @RequestParam(required = false) String username,
                                                  @RequestParam(defaultValue = "0") @PositiveOrZero(message = "page number must be zero or greater")int page,
                                                  @RequestParam(defaultValue = "10") @Max(value =50) @Positive(message = "size must be greater than zero")int size,
                                                   @RequestParam(required=false)SearchStatus searchStatus,
                                                   @RequestParam(required=false) String headline,
                                                   @RequestParam(required = false)String skillName,
                                                   @RequestParam(defaultValue ="id")String sortBy,
                                                   @RequestParam(defaultValue = "desc")String direction
                                                             ){

          validateSortingField(sortBy);
          Sort.Direction sortDirection=validateSortDirection(direction);
          Sort sort=Sort.by(sortDirection,sortBy);
          if(!sortBy.equals("id")){
              sort=sort.and(Sort.by("id"));
          }
          Pageable pageable=PageRequest.of(page,size,sort);
          return ResponseEntity.ok(userService.searchUsers(firstName,lastName,
                  username,
                  skillName!=null?skillName.trim().toLowerCase():null,
                  headline!=null?headline.trim().toLowerCase():null,
                  searchStatus,pageable));
      }

      @DeleteMapping("/me")
      public ResponseEntity<Void> deleteById(){
          Long currentUserId=securityUtils.getCurrentUser().id();
          userService.deleteUserById(currentUserId);
          return ResponseEntity.noContent().build();
      }

      @PutMapping("/me")
    public   ResponseEntity<Void> updateUser(@RequestBody @Valid UserUpdateRequest userUpdateRequest){
           AuthenticatedUser currentUser=securityUtils.getCurrentUser();
           userService.updateUser(currentUser.id(),currentUser.email(),userUpdateRequest);
           return ResponseEntity.noContent().build();
     }
     @PatchMapping("/me")
     public   ResponseEntity<Void> patchUser(@RequestBody @Valid UserPatchRequest userPatchRequest){
          AuthenticatedUser currentUser=securityUtils.getCurrentUser();
          userService.patchUser(currentUser.id(),currentUser.email(),userPatchRequest);
         return ResponseEntity.noContent().build();
     }

     //helpers
     private void validateSortingField(String field){
         Set<String> allowedSortFields=Set.of("firstName","lastName","id","username");
         if (!allowedSortFields.contains(field)) {
             throw new BadRequestException(
                     "Invalid sort field: " + field
             );
         }
     }


     private Sort.Direction validateSortDirection(String direction){
         return Sort.Direction.fromOptionalString(direction).orElseThrow(() -> new BadRequestException("direction must be asc or desc"));
     }
}
