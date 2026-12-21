package com.goat.HireHub.user;

import com.goat.HireHub.profile.CandidateProfile;
import com.goat.HireHub.user.dto.UserSummary;
import com.goat.HireHub.user.dto.UserSummaryImpl;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.TypedQuery;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.Predicate;
import jakarta.persistence.criteria.Root;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Slice;
import org.springframework.data.domain.SliceImpl;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.query.QueryUtils;
import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.List;

@Repository
public class UserRepositoryCustomImpl implements UserRepositoryCustom{
    @PersistenceContext
    private EntityManager em;
     @Override
      public Slice<UserSummary> searchUsers(Specification<User> spec,
                                            SearchStatus searchStatus,
                                            String skillName,
                                            String headline,
                                            Pageable pageable){
            CriteriaBuilder cb=em.getCriteriaBuilder();
            CriteriaQuery<UserSummaryImpl> cq=cb.createQuery(UserSummaryImpl.class);

            List<Predicate> predicates=new ArrayList<>();
         //FROM
         Root<User> user=cq.from(User.class);
         Root<CandidateProfile> profile=cq.from(CandidateProfile.class);
         //join condition (where profileId=userId)
         Predicate joinCondition=cb.equal(user.get("id"),profile.get("id"));
         predicates.add(joinCondition);
         //filter condition (filters)
         Predicate filterCondition=(spec!=null) ? spec.toPredicate(user,cq,cb):null;
         if(filterCondition!=null){
             predicates.add(filterCondition);
         }
         //search status
         Predicate status=UserSpecification.searchStatusMatches(profile,cb,searchStatus);
         if(status!=null){
              predicates.add(status);
         }
        //skill
         Predicate hasSkill=UserSpecification.hasSkill(profile,cb,cq,skillName);

         if(hasSkill!=null){
              predicates.add(hasSkill);
         }

         Predicate headlineMatch=UserSpecification.headlineMatches(profile,cb,headline);
         if(headlineMatch!=null){
              predicates.add(headlineMatch);
         }

         cq.where(predicates.toArray(new Predicate[0]));
         //select the columns
         cq.select(
                 cb.construct(
                         UserSummaryImpl.class,
                         user.get("id"),
                         user.get("firstName"),
                         user.get("lastName"),
                         profile.get("headline"),
                         profile.get("searchStatus")
                 ));
         //order by

         if(pageable.getSort().isSorted()){
              cq.orderBy(QueryUtils.toOrders(pageable.getSort(),user,cb));
         }
         TypedQuery<UserSummaryImpl> query=em.createQuery(cq);

         int pageSize=pageable.getPageSize();
         query.setFirstResult((int)pageable.getOffset());
         query.setMaxResults(pageSize+1);

         List<UserSummaryImpl> results=query.getResultList();

         boolean hasNext=results.size() > pageSize;

         if(hasNext){
               results.remove(pageSize);
         }


         return new SliceImpl<>(new ArrayList<>(results),pageable,hasNext);
      }
}
