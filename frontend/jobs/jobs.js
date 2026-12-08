
import {api} from "../auth/api.js"

const PAGE_SIZE=10
let currentPage=0
let activeSearchQuery=""
let isSearchActive=false


const jobList=document.getElementById("job-list")
const statusE1=document.getElementById("job-status")
const pageInfo=document.getElementById("page-info")

//job card
function createJobCard(job){
     const card=document.createElement("li")
     card.className="job-card"
     const body=document.createElement("div")
     body.className="job-card-body"
     const info=document.createElement("div")
     info.className="job-info"
    // job title
     const title=document.createElement("h2")
     title.className="job-title"
     const link=document.createElement("a")
     link.className="job-link"

     link.href="job.html?id="+encodeURIComponent(job.id)
     link.textContent=job.title
     
     title.appendChild(link)
     //the company that posted the job
     const company=document.createElement("p")
     company.className="job-company"
     company.textContent=job.companyName
     //location
    const location=job.location
    const locationTag=document.createElement("p")
    locationTag.className="job-meta"
    locationTag.textContent=location
     //job metadata
     const meta=document.createElement("p")
     meta.className="job-meta"
     const posted=job.createdAt?new Date(job.createdAt).toLocaleDateString():""
     meta.textContent=[
      "Posted "+posted+""
   ].filter(Boolean).join(" . ")
   info.append(title,company,locationTag,meta,createBadges(job))
  
   body.append(createAvatar(job.companyName),info)
     
   card.appendChild(body)
  
     return card
}
//loading a page of jobs
function setStatus(text){
      statusE1.textContent=text
}
let nextPage=0
const loadMoreBtn=document.getElementById("load-more-btn")
async function loadJobs(){
       setStatus(jobList.children.length===0 ? "Loading jobs...":"")
       loadMoreBtn.disabled=true
       loadMoreBtn.textContent="Loading..."
       try{
          
          const url=isSearchActive?
                     `/jobs/search?${activeSearchQuery?activeSearchQuery+"&":""}page=${nextPage}&size=${PAGE_SIZE}`
                     :`/jobs?page=${nextPage}&size=${PAGE_SIZE}`
         const response=await api.get(url,{auth:true})
              setStatus("")
              response.content.forEach(function(job){
                 jobList.appendChild(createJobCard(job))
              })
         if(jobList.children.length===0){
            setStatus("No jobs found")
         }else{
             setStatus("")
         }
          nextPage=response.number+1
          loadMoreBtn.textContent="Load more"
          if(response.last){
             loadMoreBtn.classList.add("hidden")
          }else{
             loadMoreBtn.disabled=false
          }
       }catch(error){
          setStatus(error.message)
          loadMoreBtn.textContent="Try again"
          loadMoreBtn.disabled=false
       }
}
loadMoreBtn?.addEventListener("click",loadJobs);
loadJobs()
//filters
const filtersForm=document.getElementById("filters-form")
filtersForm?.addEventListener("submit",async function(event){
       event.preventDefault()
       const filters=getActiveFilters(filtersForm)  
       const query=buildQuery(filters)
       isSearchActive=true
       activeSearchQuery=query
       currentPage=0
       nextPage=0
       jobList.replaceChildren()
       loadMoreBtn.classList.add("hidden")
       setStatus("Loading jobs...")
       try{
          const url=`/jobs/search?${activeSearchQuery?activeSearchQuery+"&":""}page=${nextPage}&size=${PAGE_SIZE}`
          const response=api.get(url,{auth:false})
          const jobs=response.content || []
          setStatus("")
          jobs.forEach(function(job){
               
               jobList.appendChild(createJobCard(job))
          })
          if(jobList.children.length===0){
              jobList.replaceChildren()
              setStatus("No jobs found")
              loadMoreBtn.classList.add("hidden")
              return
          }
             setStatus("")
             nextPage=data.number+1
             loadMoreBtn.textContent="Load more"
             if(data.last){
                 loadMoreBtn.classList.add("hidden")
             }else{
                loadMoreBtn.classList.remove("hidden")
                loadMoreBtn.disabled=false
             }
       }catch(error){
           jobList.replaceChildren()
          setStatus(error.message)
       }  
})
function getActiveFilters(form){
       const formData=new FormData(form)
       const keywords=(formData.get("keywords") || "").toString().trim ()
       const location=(formData.get("location") || "").toString().trim()
       const postedWithin=(formData.get("postedWithin") || "").toString().trim()
       const minSalary=(formData.get("minSalary") || null)
       const maxSalary=(formData.get("maxSalary") || null)
       const companyName=(formData.get("company") || "").toString().trim()
       const experienceLevel=(formData.getAll("experienceLevel") || "")
       const employmentType=(formData.getAll("employmentType") || "")
       const workplaceType=(formData.getAll("workplaceType") || "")
       return {keywords,postedWithin,location,companyName,minSalary,maxSalary,employmentType,experienceLevel,workplaceType}
}
function buildQuery(filters){
       const params=new URLSearchParams()

       if(filters.keywords){
          params.set("title",filters.keywords)
       }
       if(filters.location){
          params.set("location",filters.location)
       }

       if(filters.companyName){
          params.set("companyName",filters.companyName)
       }
       
       if(filters.minSalary){
          params.set("minSalary",filters.minSalary.trim())
       }

       if(filters.maxSalary){
          params.set("maxSalary",filters.maxSalary)
       }
       if(filters.postedWithin){
          params.set("datePosted",filters.postedWithin)
       }

       filters.workplaceType.forEach((type)=>{
           params.append("workplaceType",type)
       })
       filters.employmentType.forEach((type)=>{
           params.append("employmentType",type)
       })

       filters.experienceLevel.forEach((level)=>{
          params.append("experienceLevel",level)
       })
     return params.toString()
}
const clearFiltersBtn=document.getElementById("clear-btn")
clearFiltersBtn?.addEventListener("click",function(event){
     event.preventDefault()
     if(filtersForm){
       filtersForm.reset()
     }
     document.querySelectorAll(".filter .filter-count").forEach((badge)=>{
          badge.textContent=""
          badge.classList.add("hidden")
     })
     isSearchActive=false;
     activeSearchQuery=""
     currentPage=0
     nextPage=0
     jobList.replaceChildren()
     loadMoreBtn.classList.add("hidden")
     loadJobs()
})

function updateFilterCount(form){
    if(!form) return ;
    form.querySelectorAll(".filter").forEach((filterBox)=>{
          const badge=filterBox.querySelector(".filter-count")
          if(!badge) return

          const checkBoxes=filterBox.querySelectorAll('input[type="checkbox"]:checked')
          const count=checkBoxes.length

          if(count>0){
              badge.textContent=String(count)
              badge.classList.remove("hidden")
          }else{
               badge.textContent=""
               badge.classList.add("hidden")
          }
    })
}
filtersForm?.addEventListener("change",()=>{
    updateFilterCount(filtersForm)
})