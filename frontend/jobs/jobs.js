
const PAGE_SIZE=10
let currentPage=0

const jobList=document.getElementById(".job-list")
const statusE1=document.getElementById(".job-status")
const prevBtn=document.getElementById(".prev-btn")
const nextBtn=document.getElementById(".next-btn")
const pageInfo=document.getElementById(".page-info")
const loginLink=document.getElementById(".login-link")
const logoutBtn=document.getElementById(".logout-btn")

if(getToken()){
     loginLink.classList.add("hidden")
     logoutBtn.classList.remove("hidden")
}

logoutBtn.addEventListener("click",function(){
     clearToken()
     window.location.reload()
})



//job card
function createJobCard(job){
     const card=document.createElement("li")
     card.className="job-card"
    // job title
     const title=document.createElement("h2")
     title.className="job-title"
     title.textContent=job.title;
     //the company that posted the job
     const company=document.createElement("p")
     company.className="job-company"
     company.textContent=job.companyName
    
     //job metadata
     const meta=document.createElement("p")
     meta.className="job-meta"
     const posted=job.createdAt?new Date(job.createdAt).toLocaleDateString():""
     meta.textContent=job.location+(posted? " .Posted "+posted: "")
  
     card.append(title,company,meta)

     return card
}