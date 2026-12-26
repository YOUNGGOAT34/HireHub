
import { api,getToken } from "../utils/api.js"
import { formatDate,createBadges,hidePageMessage,showPageMessage,setStatus,createAvatar, jobLoadingTemplate } from "../utils/utils.js"

const params = new URLSearchParams(window.location.search)
const jobId = params.get("id")
const detailEl = document.getElementById("job-detail")
const titleEl = document.getElementById("job-title")
const companyEl = document.getElementById("job-company")
const metaEl = document.getElementById("job-meta")
const sectionsEl = document.getElementById("job-sections")
const badgesEl = document.getElementById("job-badges")
const avatarEl = document.getElementById("job-avatar")
const SECTIONS = [
     { key: "description", title: "About the role" },
     { key: "responsibilities", title: "Responsibilities" },
     { key: "Qualifications", title: "Qualifications" },
     { key: "preferredQualifications", title: "preferred qualifications" },
     { key: "niceToHave", title: "Nice To Have" },
     { key: "aboutUs", title: "About us" }
]

if(!getToken()){
      const returnUrl=window.location.search
      window.location.replace(`../auth/index.html?redirect=${encodeURIComponent(returnUrl)}`)
}

const backLink=document.querySelector(".back-link")
if(backLink){
      if(document.referrer && document.referrer.startsWith(window.location.origin)){
          
          if(document.referrer.includes("jobs")){
                 if(document.referrer.includes("recommended")){
                      backLink.textContent="⬅Back to recommended jobs"
                 }else{

                      backLink.textContent="⬅Back to jobs"
                 }
          }else{
                backLink.textContent="⬅Back"
          }
      
          backLink.addEventListener("click",(event)=>{
                   event.preventDefault()
                   history.back()
          })
      }
}

function createSection(title, value) {
     const section = document.createElement("section")
     section.className = "job-section"
     const heading = document.createElement("h2")
     heading.textContent = title;
     section?.appendChild(heading)

     if (Array.isArray(value)) {
          const list = document.createElement("ul")
          value.forEach(function (item) {

               const li = document.createElement("li")
               li.textContent = item.content
               list.appendChild(li)
          })
          section?.appendChild(list)
     } else {
          const paragraph = document.createElement("p")
          paragraph.textContent = value;
          section?.appendChild(paragraph)
     }
     return section
}
//rendering the job
function isEmpty(value) {
     return !value || (Array.isArray(value) && value.length === 0)
}
const applyBtn = document.getElementById("apply-btn")
let currentJobUrl = ""
applyBtn?.addEventListener("click", function (event) {
     event.preventDefault()
     if (!currentJobUrl) {
          return
     }
     window.location.href = currentJobUrl
})
function renderJob(job) {
     document.title = job.title + " | HireHub"
     titleEl.textContent = job.title
     companyEl.textContent = job.companyName
     const posted = formatDate(job.createdAt)
     const parts = [job.location, posted ? "Posted " + posted : "", "Job ID: " + job.id]
     metaEl.textContent = parts.filter(Boolean).join(" . ")
     badgesEl?.replaceChildren(createBadges(job))
     sectionsEl?.replaceChildren()
     SECTIONS.forEach(function (section) {
          const value = job[section.key]
          if (!isEmpty(value)) {
               sectionsEl.appendChild(createSection(section.title, value))
          }
     })
     avatarEl?.replaceChildren(createAvatar(job.companyName, "avatar-lg"))
     currentJobUrl = job.url || ""
}
const pageMessage=document.getElementById("job-message")
async function loadJob() {
     let skeleton=null
     if (!jobId) {
          setStatus("No job selected")
          return
     }

     const timeoutId=setTimeout(()=>{
          skeleton=jobLoadingTemplate()
          detailEl.before(skeleton)
     },100)

     setStatus("Loading job")
     try {
          const results = await Promise.all(
               [

                    api.get("/jobs/" + encodeURIComponent(jobId)),
                    api.get("/jobs/" + encodeURIComponent(jobId) + "/requirements")
               ]
          )
          hidePageMessage(pageMessage)
          const job = Object.assign({}, results[0], results[1])
          renderJob(job)
          setStatus("")
          detailEl.classList.remove("hidden")
     } catch (error) {
          showPageMessage("Could not load job",error.message,pageMessage,null,loadJob)
     }finally{
          clearTimeout(timeoutId)
          skeleton.remove()
           setStatus("")
     }
}
loadJob()
