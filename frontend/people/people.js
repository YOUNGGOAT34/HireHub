
import {getToken} from "../utils/api.js"
import {api} from "../utils/api.js"

(()=>{
    
    if(!getToken()){
          window.location.href="../auth/index.html"
    }

    let currentData=null

    function createAvatar({ src = "", alt = "", size = "md" } = {}) {
            const wrapper = document.createElement("div");
            wrapper.className = `avatar avatar-${size}`;

            const img = document.createElement("img");
            img.className = "avatar-img";
            img.alt = alt;

            const svgNS = "http://www.w3.org/2000/svg";
            const svg = document.createElementNS(svgNS, "svg");
            svg.setAttribute("class", "avatar-placeholder");
            svg.setAttribute("viewBox", "0 0 24 24");
            svg.setAttribute("aria-hidden", "true");

            const circle = document.createElementNS(svgNS, "circle");
            circle.setAttribute("cx", "12");
            circle.setAttribute("cy", "8");
            circle.setAttribute("r", "4");

            const path = document.createElementNS(svgNS, "path");
            path.setAttribute("d", "M4 21c0-4.4 3.6-8 8-8s8 3.6 8 8z");

            svg.append(circle, path);

            if (src) {
                img.src = src;
                img.hidden = false;
                svg.hidden = true;

                // Fallback to placeholder if the image fails to load
                img.onerror = () => {
                img.hidden = true;
                svg.hidden = false;
                };
            } else {
                img.hidden = true;
                svg.hidden = false;
            }

            wrapper.append(img, svg);
            return wrapper;
            }

    function createUserCard(){
           //users are an unordered list of lists and each user is a list
           //the list holding the user card
           const li=document.createElement("li")
           li.className="person-card"
           
           svg=createAvatar()

           //person info
           const infoDiv=document.createElement("div")
           infoDiv.classList="person-info"
         
           const name=document.createElement("h2")
           name.className="person-name"

           const headline=document.createElement("p")
           headline.className="person-headline"

           const metaDiv=document.createElement("div")
           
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

