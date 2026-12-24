
import {api} from "../utils/api.js"

const PAGE_SIZE=10
let nextPage=0;

(()=>{
      
    async function loadCompanies(){
     const pageMessage=document.getElementById("companies-message")
        try{
             
             const data=await api.get(`/companies?page=${nextPage}&size=${PAGE_SIZE}`)
             const companies=data.content || []
             console.log(companies)
        }catch(error){
             console.log(error.message) 
        }
    }

     loadCompanies()
})()