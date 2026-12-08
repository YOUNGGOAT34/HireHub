
import {api} from "../auth/api.js"

const params=new URLSearchParams(window.location.search)
const jobId=params.get("id")
const statusE1=document.getElementById("job-status")
const detailE1=document.getElementById("job-detail")
const titleE1=document.getElementById("job-title")
const companyE1=document.getElementById("job-company")
const metaE1=document.getElementById("job-meta")
const sectionsE1=document.getElementById("job-sections")
const badgesE1=document.getElementById("job-badges")
const avatarE1=document.getElementById("job-avatar")

const SECTIONS=[
     {key:"description",title:"About the role"},
     {key:"responsibilities",title:"Responsibilities"},
     {key:"Qualifications",title:"Qualifications"},
     {key:"preferredQualifications",title:"preferred qualifications"},
     {key:"niceToHave",title:"Nice To Have"},
     {key:"aboutUs",title:"About us"}
]

function setStatus(text){
      statusE1.textContent=text;
}

function createSection(title,value){
      const section=document.createElement("section")
      section.className="job-section"
      const heading=document.createElement("h2")
      heading.textContent=title;
      section?.appendChild(heading)

      if(Array.isArray(value)){
         const list=document.createElement("ul")
         value.forEach(function(item){
           
              const li=document.createElement("li")
              li.textContent=item.content
              list.appendChild(li)
         })
         section?.appendChild(list)
      }else{
           const paragraph=document.createElement("p")
           paragraph.textContent=value;
           section?.appendChild(paragraph)
      }

      return section
}
//rendering the job
function isEmpty(value){
     return !value || (Array.isArray(value) && value.length===0)
}
const applyBtn=document.getElementById("apply-btn")
let currentJobUrl=""
applyBtn?.addEventListener("click",function(event){
      event.preventDefault()
      if(!currentJobUrl){
          return
     }
     window.location.href=currentJobUrl
}) 
function renderJob(job){
     document.title=job.title+ " | HireHub"
     titleE1.textContent=job.title
     companyE1.textContent=job.companyName
     const posted=formatDate(job.createdAt)
     const parts=[job.location,posted?"Posted "+posted:"","Job ID: "+job.id]
     metaE1.textContent=parts.filter(Boolean).join(" . ")
     badgesE1?.replaceChildren(createBadges(job))
     sectionsE1?.replaceChildren()
     SECTIONS.forEach(function(section){
           const value=job[section.key]
           if(!isEmpty(value)){
                sectionsE1.appendChild(createSection(section.title,value))
           }
     })
     avatarE1?.replaceChildren(createAvatar(job.companyName,"avatar-lg"))
     currentJobUrl=job.url || ""
}
async function loadJob(){
          if(!jobId){
                setStatus("No job selected")
                return
          }
          setStatus("Loading job")
          try{
                const results=await Promise.all(
                     [
                          
                          api.get("/jobs/"+encodeURIComponent(jobId)),
                          api.get("/jobs/"+encodeURIComponent(jobId)+"/requirements")
                     ]
                )
                const job=Object.assign({},results[0],results[1])      
                renderJob(job)
                setStatus("")
                detailE1.classList.remove("hidden")
          }catch(error){
                setStatus(error.message)
          }
     }
     loadJob()
