
import {getToken} from "../utils/api.js"
import {api} from "../utils/api.js"

(()=>{
    
    if(!getToken()){
          window.location.href="../auth/index.html"
    }

    let currentData=null

    function createUserCard(){
           //users are an unordered list of lists and each user is a list
           //the list holding the user card
           const li=document.createElement("li")
    }
    async function init(){
         try{ 

            const data=await api.get("/users") 
             console.log(data.content)
         }catch(error){
            console.log(error.message)
         }
    }
    if(!currentData) init()
   
      
})()

