
import {api} from "../utils/api.js"
import { showPageMessage } from "../utils/utils.js";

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
    async function loadCompanies(){
        try{
             
             const data=await api.get(`/companies?page=${nextPage}&size=${PAGE_SIZE}`)
             const companies=data.content || []

             const cards=companies.map((company)=>createCompanyCard(company))
             companyList.append(...cards)
            
             
        }catch(error){
             showPageMessage("Could not load companies",error.message,pageMessage,loadMoreBtn,loadCompanies)
        }
    }
     loadCompanies()
})()