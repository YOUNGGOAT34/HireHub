
import { api} from "../utils/api.js"
import {setStatus,createJobCard,showPageMessage ,hidePageMessage} from "../utils/utils.js"

const PAGE_SIZE = 10
let currentPage = 0
let activeSearchQuery = ""
let isSearchActive = false

const jobList = document.getElementById("job-list")

//loading a page of jobs
let nextPage = 0
const loadMoreBtn = document.getElementById("load-more-btn")
const pageMessage=document.getElementById("jobs-message")

async function loadJobs() {
   setStatus(jobList.children.length === 0 ? "Loading jobs..." : "")
   loadMoreBtn.disabled = true
   loadMoreBtn.textContent = "Loading..."
   try {
      const url=`/jobs${activeSearchQuery?"/search?"+activeSearchQuery+"&":"?"}page=${nextPage}&size=${PAGE_SIZE}`
      const response = await api.get(url, { auth: true })
      const jobs=response.content || []
      if(nextPage===0 && jobs.length===0){
         showPageMessage(
                 activeSearchQuery?"No matches found":"No jobs yet",
                 activeSearchQuery?"Try a different search":"Try again later",
                 pageMessage,
                 loadMoreBtn
           )
           return
      }

      hidePageMessage(pageMessage)
      jobs.forEach(function (job) {
         jobList.appendChild(createJobCard(job))
        
      })

      nextPage = response.number + 1
      loadMoreBtn.textContent = "Load more"
      loadMoreBtn.hidden=response.last
      loadMoreBtn.disabled =response.last
      
   }catch (error) {
      // jobList.replaceChildren()
      showPageMessage("Could not load jobs",error.message,pageMessage,loadMoreBtn,loadJobs)
     
   }finally{
        setStatus("")
   }
}
loadMoreBtn?.addEventListener("click", loadJobs);
loadJobs()
//filters
const filtersForm = document.getElementById("filters-form")
filtersForm?.addEventListener("submit", async function (event) {
   event.preventDefault()
   const filters = getActiveFilters(filtersForm)
   const query = buildQuery(filters)
   if(!query && !activeSearchQuery) return

   isSearchActive = true
   activeSearchQuery = query || null
   currentPage = 0
   nextPage = 0
   jobList.replaceChildren()
   loadJobs()
})
function getActiveFilters(form) {
   const formData = new FormData(form)
   const keywords = (formData.get("keywords") || "").toString().trim()
   const location = (formData.get("location") || "").toString().trim()
   const postedWithin = (formData.get("postedWithin") || "").toString().trim()
   const minSalary = (formData.get("minSalary") || null)
   const maxSalary = (formData.get("maxSalary") || null)
   const companyName = (formData.get("company") || "").toString().trim()
   const experienceLevel = (formData.getAll("experienceLevel") || "")
   const employmentType = (formData.getAll("employmentType") || "")
   const workplaceType = (formData.getAll("workplaceType") || "")
   return { keywords, postedWithin, location, companyName, minSalary, maxSalary, employmentType, experienceLevel, workplaceType }
}
function buildQuery(filters) {
   const params = new URLSearchParams()

   if (filters.keywords) {
      params.set("title", filters.keywords)
   }
   if (filters.location) {
      params.set("location", filters.location)
   }

   if (filters.companyName) {
      params.set("companyName", filters.companyName)
   }

   if (filters.minSalary) {
      params.set("minSalary", filters.minSalary.trim())
   }

   if (filters.maxSalary) {
      params.set("maxSalary", filters.maxSalary)
   }
   if (filters.postedWithin) {
      params.set("datePosted", filters.postedWithin)
   }

   filters.workplaceType.forEach((type) => {
      params.append("workplaceType", type)
   })
   filters.employmentType.forEach((type) => {
      params.append("employmentType", type)
   })

   filters.experienceLevel.forEach((level) => {
      params.append("experienceLevel", level)
   })
   return params.toString()
}
const clearFiltersBtn = document.getElementById("clear-btn")
clearFiltersBtn?.addEventListener("click", function (event) {
   event.preventDefault()
   filtersForm?.reset()
   document.querySelectorAll(".filter .filter-count").forEach((badge) => {
      badge.textContent = ""
      badge.classList.add("hidden")
   })
   isSearchActive = false;
   activeSearchQuery = ""
   currentPage = 0
   nextPage = 0
   jobList.replaceChildren()
   loadMoreBtn.hidden=true
   loadJobs()
})

function updateFilterCount(form) {
   if (!form) return;
   form.querySelectorAll(".filter").forEach((filterBox) => {
      const badge = filterBox.querySelector(".filter-count")
      if (!badge) return

      const checkBoxes = filterBox.querySelectorAll('input[type="checkbox"]:checked')
      const count = checkBoxes.length

      if (count > 0) {
         badge.textContent = String(count)
         badge.classList.remove("hidden")
      } else {
         badge.textContent = ""
         badge.classList.add("hidden")
      }
   })
}
filtersForm?.addEventListener("change", () => {
   updateFilterCount(filtersForm)
})