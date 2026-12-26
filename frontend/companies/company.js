import { api } from "../utils/api.js"
import { createJobCard, INDUSTRY_LABELS } from "../utils/utils.js"


(()=>{
    
    const params=new URLSearchParams(window.location.search)
    const companyId=params.get("id")
    const mainPage=document.getElementById("company-page")
    const jobsBtn=document.getElementById("tab-jobs")
    const peopleBtn=document.getElementById("tab-people")
    const aboutBtn=document.getElementById("tab-about")
    const tabs=[jobsBtn,peopleBtn,aboutBtn].filter(Boolean)
    async function loadCompanyPeople(){
        const companyJobs=document.getElementById("company-jobs")
          try{
              const data=await api.get(`/jobs/search?companyId=${companyId}`)
              const jobs=data.content || []
              const cards=jobs.map((job)=>createJobCard(job))
             
              companyJobs.append(...cards)
          }catch(error){
             console.log(error.message)
          }
    }
    tabs.forEach((clickedTab)=>{
           clickedTab.addEventListener("click",()=>{
                tabs.forEach((tab)=>{
                        const isSelected=tab==clickedTab
                        tab.setAttribute("aria-selected",String(isSelected))

                        const panelId=tab.getAttribute("aria-controls")
                        
                        const panel=panelId? document.getElementById(panelId) : null
                        if(panel) panel.hidden=!isSelected
                })

                if(clickedTab===jobsBtn){
                     if(!companyId) return
                     loadCompanyPeople()
                     
                }
           })
    })
    

    function renderCompany(company){
          const companyName=document.getElementById("company-name")
          companyName.textContent=company.name || ""
          const tagline=document.getElementById("company-tagline")
          tagline.textContent=company.tagline || ""
          const industry=document.getElementById("company-industry")
          industry.textContent=company.industry?`${INDUSTRY_LABELS[company.industry]}·`:""
          const location=document.getElementById("company-location")
          location.textContent=company.location?`${company.location} ·`: ""
          const companyLink=document.getElementById("company-website")
          companyLink.textContent="visit our website"
          const companyDescription=document.getElementById("company-about")
          companyDescription.textContent=company.description || ""
          const jobCount=document.getElementById("jobs-count")
          jobCount.textContent=company.openJobs || "0"
          const peopleCount=document.getElementById("people-count")
          peopleCount.textContent=company.employeesCount || "0"
          
    }
   
    function setLoadingState(failed){
            mainPage.classList.remove("is-loading")
            if(failed) mainPage.classList.add("load-failed")
            mainPage.setAttribute("aria-busy","false")
    }
   
    async function loadCompany(){
          if(!companyId){
              setLoadingState(true)
              return
          } 
           try{
             const data=await api.get(`/companies/${companyId}`)
             setLoadingState(false)
             renderCompany(data)
           }catch(error){
        
               setLoadingState(true)
               console.log(error)
           }
    }
    loadCompany()
     
})()