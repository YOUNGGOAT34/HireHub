
import {api} from "../utils/api.js"
import { showPageMessage,hidePageMessage} from "../utils/utils.js";

const PAGE_SIZE=10
let nextPage=0;

(()=>{

const INDUSTRY_LABELS={
         FINTECH:"Fintech",
          HEALTHTECH:"Healthtech",
          EDTECH:"Edtech",
          ECOMMERCE:"Ecommerce",
          SAAS_CLOUD:"Saas cloud",
          AI_DATA:"AI Data",
          CYBERSECURITY:"Cybersecurity",
          TELECOM:"Telecom",
          LOGISTICS:"Logistics",
          MEDIA_ENTERTAINMENT:"Media Entertainment",
          CONSULTING:"Consulting",
          OTHER:"Other"
}

function populateIndustrySelect(selectElement){
       if(!selectElement) return

       const options=Object.entries(INDUSTRY_LABELS).map(
               ([value,label])=>{
                     const option=document.createElement("option")
                     option.value=value
                     option.textContent=label
                     return option
               }
       )

       selectElement.append(...options)
}

const industrySelect=document.getElementById("industry-filter")
populateIndustrySelect(industrySelect)

function getActiveFilters(form){
       const formData=new FormData(form)
       const name=(formData.get("q") || "").trim().toString()
       const industry=(formData.get("industry") || null)
       const location=(formData.get("location") || "").trim().toString()
       return {name,industry,location}
}

function buildQuery(filters){
        const params=new URLSearchParams()
        for(const [key,value] of Object.entries(filters)){
           if(value!==undefined && value!==null && value!=="") params.set(key,value)
        }
     return params.toString()
}

function createLoadingCard(){
       const cardTemplate=document.getElementById("company-skeleton-template")
       const card=cardTemplate.content.firstElementChild.cloneNode(true)
       return card
}

function createCompanyCard(company){
        const companyTemplate=document.getElementById("company-card-template")
        const card=companyTemplate.content.firstElementChild.cloneNode(true)
        const link=card.querySelector(".company-link")
        link.href=`company.html?id=${company.id}`
        link.textContent=company.name

        const tagline=card.querySelector(".company-tagline")
        tagline.textContent=company.tagline
        const companyMeta=card.querySelector(".company-meta")
        companyMeta.textContent=`${INDUSTRY_LABELS[company.industry]} · ${company.location}`

        const badge=card.querySelector(".badge")
        badge.textContent=company.openJobs>0?`${company.openJobs} open jobs`:"No open jobs"
        return card
}

const companyList=document.getElementById("companies-list")
const pageMessage=document.getElementById("companies-message")
const loadMoreBtn=document.getElementById("load-more")

   let activeSearchQuery=null
  const searchFiltersForm=document.getElementById("companies-filters")
  const clearFiltersBtn=document.getElementById("clear-filters")
  clearFiltersBtn?.addEventListener("click",(event)=>{
        event.preventDefault()
        searchFiltersForm.reset()
  })
  searchFiltersForm?.addEventListener("submit",(event)=>{
        event.preventDefault()
        const filters=getActiveFilters(searchFiltersForm)
        const query=buildQuery(filters)

        if(query===(activeSearchQuery || "")) return
        nextPage=0
        activeSearchQuery=query || null
        companyList.replaceChildren()
        loadCompanies()
  })

   
   async function loadCompanies(){
        let skeletons=[]
        const timeoutId=setTimeout(()=>{
             for(let i=0;i<PAGE_SIZE;i++){
                       skeletons.push(createLoadingCard())
                    }
                    companyList.append(...skeletons)
        },100)
        try{
             loadMoreBtn.disabled=true
             const url=`/companies${activeSearchQuery?"/search?"+activeSearchQuery+"&"
               :"?"}page=${nextPage}&size=${PAGE_SIZE}`
             
             const data=await api.get(url)
             const companies=data.content || []
             if(nextPage===0 && companies.length===0){
                   
                   loadMoreBtn.disabled=true
                   loadMoreBtn.hidden=true
                   showPageMessage(activeSearchQuery?"No matches found":"No companies yet",
                                   activeSearchQuery?"Try a different search":"check again later",
                                   pageMessage
                              )
                   return
             }
             const cards=companies.map((company)=>createCompanyCard(company))
             companyList.append(...cards)
             hidePageMessage(pageMessage)
             nextPage=data.number+1
             loadMoreBtn.hidden=data.last
             loadMoreBtn.disabled=data.last
        }catch(error){
             showPageMessage("Could not load companies",error.message,pageMessage,loadMoreBtn,loadCompanies)
        }finally{
            clearTimeout(timeoutId)
            skeletons.forEach((skeleton)=>skeleton.remove())
        }
    }
     loadCompanies()
     loadMoreBtn.addEventListener("click",loadCompanies)
})()