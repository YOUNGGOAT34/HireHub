
import {getToken} from "../utils/api.js"

(()=>{
    
    if(!getToken()){
          window.location.href="../auth/index.html"
    }
      
})()

