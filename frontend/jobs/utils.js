
function formatEnum(value){
     if(!value){
         return ""
     }
     const text =String(value).toLowerCase().replace(/_/g," ")
     return text.charAt(0).toUpperCase()+text.slice(1)
}
function formatDate(isoString){
     return isoString? new Date(isoString).toLocaleDateString():""
}
function formatSalary(salary){
       if(!salary){
         return ""
       }
       const formattedSalary=new Intl.NumberFormat("en-KE",{
             style:"currency",
             currency:"KES",
       }).format(job.salary)
     return formatSalary
}
function createBadge(text){
     const badge=document.createElement("span")
     badge.className="badge"
     badge.textContent=text
     return badge
}
function createBadges(job){
     const wrapper=document.createElement("div")
     wrapper.className="badges";
    
     [
         formatEnum(job.workPlaceType),
         formatEnum(job.employmentType),
         formatEnum(job.experienceLevel),
         formatSalary(job.salary)
         
     ].filter(Boolean)
      .forEach(function(text){
            wrapper.appendChild(createBadge(text))
      })
      return wrapper
}
function getInitial(name){
     const trimmed=(name || "").trim();
     return trimmed ? Array.from(trimmed)[0].toUpperCase():"?"
}

