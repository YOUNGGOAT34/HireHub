import { api } from "../utils/api.js"
import { createJobCard, hidePageMessage, INDUSTRY_LABELS,jobLoadingTemplate, showPageMessage } from "../utils/utils.js"


(()=>{
    
    const params=new URLSearchParams(window.location.search)
    const companyId=params.get("id")
    const mainPage=document.getElementById("company-page")
    const jobsBtn=document.getElementById("tab-jobs")
    const peopleBtn=document.getElementById("tab-people")
    const aboutBtn=document.getElementById("tab-about")
    const tabs=[jobsBtn,peopleBtn,aboutBtn].filter(Boolean)
    const companyJobs=document.getElementById("company-jobs")
    const loadMoreJobsBtn=document.getElementById("jobs-load-more")
    const emptyJobsMessage=document.getElementById("jobs-empty")
    const loadedTabs=new Set(["tab-count"])
    let nextPage=0
    const jobsPageMessage=document.getElementById("jobs-message")
    const pageMessage=document.getElementById("company-message")
    async function loadCompanyJobs(){
        const skeletons=[]
         const timeoutId=setTimeout(()=>{
              
             for(let i=0;i<3;i++){
                  skeletons.push(jobLoadingTemplate())
             }
             companyJobs.append(...skeletons)
         },100)
          
          try{
              const data=await api.get(`/jobs/search?companyId=${companyId}&page=${nextPage}`)
              const jobs=data.content || []
              if(nextPage==0 && jobs.length===0){
                    emptyJobsMessage.hidden=false
                    return
              }
              emptyJobsMessage.hidden=true
              const cards=jobs.map((job)=>createJobCard(job,false))
              companyJobs.append(...cards)
              nextPage=data.number+1
              loadMoreJobsBtn.hidden=data.last
              loadMoreJobsBtn.disabled=data.last
          }catch(error){
              loadedTabs.delete("tab-jobs")
              showPageMessage("Could not load company jobs",error.message,jobsPageMessage,loadMoreJobsBtn,loadCompanyJobs,"Try again")
            }finally{
              clearTimeout(timeoutId)
              skeletons.forEach((skeleton)=>skeleton.remove())
          }
    }

    loadMoreJobsBtn?.addEventListener("click",loadCompanyJobs)
      
    tabs.forEach((clickedTab)=>{
           clickedTab.addEventListener("click",()=>{
                tabs.forEach((tab)=>{
                        const isSelected=tab==clickedTab
                        tab.setAttribute("aria-selected",String(isSelected))

                        const panelId=tab.getAttribute("aria-controls")
                        
                        const panel=panelId? document.getElementById(panelId) : null
                        if(panel) panel.hidden=!isSelected
                })
               
                if(loadedTabs.has(clickedTab.id) || !companyId) return
                loadedTabs.add(clickedTab.id)
                if(clickedTab===jobsBtn){
                     loadCompanyJobs()
                     
                }
           })
    })
    

    function renderCompany(company){
          const companyName=document.getElementById("company-name")
          companyName.textContent=company.name || ""
          const tagline=document.getElementById("company-tagline")
          tagline.textContent=company.tagline || ""
          const industry=document.getElementById("company-industry")
          industry.textContent=company.industry?`${INDUSTRY_LABELS[company.industry]} ·`:""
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
            setLoadingState(false)
             const data=await api.get(`/companies/${companyId}`)
             hidePageMessage(pageMessage)
             renderCompany(data)
           }catch(error){
               setLoadingState(true)
               showPageMessage("An Error occurred",error.message,pageMessage,null,loadCompany)
           }
          
    }
    loadCompany()
})()