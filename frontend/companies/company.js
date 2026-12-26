import { api } from "../utils/api.js"

(()=>{
    
    const params=new URLSearchParams(window.location.search)
    const companyId=params.get("id")

    async function loadCompany(){
           try{
             const data=await api.get(`/companies/${companyId}`)
             console.log(data)
           }catch(error){
               console.log(error)
           }
    }
    loadCompany()
     
})()