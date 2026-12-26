import { api } from "../utils/api.js"
import { INDUSTRY_LABELS } from "../utils/utils.js"

(()=>{
    
    const params=new URLSearchParams(window.location.search)
    const companyId=params.get("id")
    const mainPage=document.getElementById("company-page")
    function renderCompany(company){
          const companyName=document.getElementById("company-name")
          companyName.textContent=company.name || ""
          const tagline=document.getElementById("company-tagline")
          tagline.textContent=company.tagline || ""
          const industry=document.getElementById("company-industry")
          industry.textContent=INDUSTRY_LABELS[company.industry]
          
    }
   
    function setLoadingState(failed){
            mainPage.classList.remove("is-loading")
            if(failed) mainPage.classList.add("load-failed")
            mainPage.setAttribute("aria-busy","false")
    }
   
    async function loadCompany(){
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