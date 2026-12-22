
import { getToken,api } from "../utils/api.js"


(()=>{
     
      if(!getToken()){
          window.location.href="../auth/index.html?redirect=../jobs/recommended.html"
          return
      } 
      
      async function getRecommendedJobs(){
             try{
                 const data=await api.get("/users")
             }catch(error){
                  console.log(error)
             }
      }
      getRecommendedJobs()
})()