
import {api} from "../utils/api.js"
import { showPageMessage } from "../utils/utils.js";

const PAGE_SIZE=10
let nextPage=0;

(()=>{

   function createCompanyLogo(){
          const companyLogo=document.createElement("div")
          companyLogo.className="company-logo"

          const img=document.createElement("company-logo-img")
          img.setAttribute("alt","")
          img.hidden=true
         
          const svg=document.createElement("svg")
          svg.className="compay-logo-placeholder"
          svg.setAttribute("viewBox","0 0 24 24")
          svg.setAttribute("aria-hidden","true")
          companyLogo.append(img,svg)
          const pathData = [
                    "M6 22V4a2 2 0 0 1 2-2h8a2 2 0 0 1 2 2v18Z",
                    "M6 12H4a2 2 0 0 0-2 2v6a2 2 0 0 0 2 2h2",
                    "M18 9h2a2 2 0 0 1 2 2v9a2 2 0 0 1-2 2h-2",
                    "M10 6h4",
                    "M10 10h4",
                    "M10 14h4",
                    "M10 18h4"
               ]
          const paths=pathData.map((d)=>{
                 const path=document.createElement("path")
                 path.setAttribute("d",d)
                 return path
          })
          svg.append(...paths)
          return companyLogo
   }
     
   function createCompanyCard(company){
          const companyContainer=document.createElement("li")
          companyContainer.className="company-card"

          const companyLogo=createCompanyLogo()
           /*
              title,total open jobs
           */
          const companyInfoDiv=document.createElement("div")
          companyInfoDiv.className="company-info"

          const companyName=document.createElement("h2")
          companyName.className="company-name"

          const companyLink=document.createElement("a")
          companyLink.className="company-link"
          const openJobs=document.createElement("span")
          openJobs.className="badge badge-jobs"
          openJobs.hidden=true
          
          companyInfoDiv.append(companyName,openJobs)
          companyContainer.append(companyLogo,companyInfoDiv)
          return companyContainer
   } 

   const pageMessage=document.getElementById("companies-message")
   const loadMoreBtn=document.getElementById("load-more")
    async function loadCompanies(){
        try{
             
             const data=await api.get(`/companies?page=${nextPage}&size=${PAGE_SIZE}`)
             const companies=data.content || []
             console.log(companies)
        }catch(error){
             showPageMessage("Could not load companies",error.message,pageMessage,loadMoreBtn,loadCompanies)
        }
    }
     loadCompanies()
})()