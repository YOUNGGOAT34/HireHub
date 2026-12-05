
const params=new URLSearchParams(window.location.search)
const jobId=params.get("id")

const statusE1=document.getElementById("job-status")
const detailE1=document.getElementById("job-detail")
const titleE1=document.getElementById("job-title")
const companyE1=document.getElementById("job-company")
const metaE1=document.getElementById("job-meta")
const sectionsE1=document.getElementById("job-sections")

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
      section.appendChild(heading)

      if(Array.isArray(value)){
         const list=document.createElement("ul")
         value.forEach(function(item){
              const li=document.createElement("li")
              li.textContent=item
              list.appendChild(li)
         })

         section.appendChild(li)
      }else{
           const paragraph=document.createElement("p")
           paragraph.textContent=value;
           section.appendChild(paragraph)
      }

      return section
}

//rendering the job
function isEmpty(value){
     return !value | (Array.isArray(value) && value.length===0)
}

function renderJob(job){
     document.title=job.title+ " | HireHub"
     titleE1.textContent=job.title
     companyE1.textContent=job.companyName
     
}