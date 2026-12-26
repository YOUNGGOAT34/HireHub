package com.goat.HireHub.company;

import com.goat.HireHub.company.dto.CompanyResponseSummary;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Slice;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface CompanyRepository extends JpaRepository<Company,Long>, JpaSpecificationExecutor<Company> {

    @Query(
            """
                SELECT new com.goat.HireHub.company.dto.CompanyResponseSummary(
                    c.id,
                    c.name,
                     c.tagline,
                    c.industry,
                    c.location,
                    c.openJobsCount
                )
                FROM Company c
                   \s"""
    )
    Slice<CompanyResponseSummary> findAllSummaries(Pageable pageable);
    @Modifying
    @Query(value= """
               UPDATE companies
                        SET company_name=COALESCE( :name,company_name),
                            company_description=COALESCE( :description,company_description)
                        WHERE company_id= :id
                        AND(
                             company_name IS DISTINCT FROM COALESCE( :name,company_name)
                             OR company_description IS DISTINCT FROM COALESCE( :description,company_description)
                        )
            """,nativeQuery = true)
    void patchCompany(@Param("id")Long companyId,
                      @Param("name") String name,
                      @Param("description") String description
                      );


    @Modifying
    @Query(value= """
               UPDATE companies
                        SET company_name= :name,
                            company_description= :description,
                        WHERE company_id= :id
                        AND(
                             company_name IS DISTINCT FROM  :name
                             OR company_description IS DISTINCT FROM  :description
                        )
            """,nativeQuery = true)
    void updateCompany(@Param("id")Long companyId,
                      @Param("name") String name,
                      @Param("description") String description
    );

}
