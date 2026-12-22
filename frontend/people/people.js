
import {getToken} from "../utils/api.js"
import {api} from "../utils/api.js"
import { showPageMessage,hidePageMessage, STATUS_LABELS } from "../utils/utils.js"

(()=>{
    
    if(!getToken()){
          window.location.replace("../auth/index.html")
          return
    }

    let currentData=null
    let nextPage = 0
    const PAGE_SIZE = 10
    const userList=document.getElementById("people-list")
    const pageMessage=document.getElementById("people-message")
    const loadMoreBtn=document.getElementById("load-more-btn")
    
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

    function createUserCard(user){
           //users are an unordered list of lists and each user is a list
           //the list holding the user card
           const li=document.createElement("li")
           li.className="person-card"
            
           const avatar=createAvatar()
            
           //person info
           const infoDiv=document.createElement("div")
           infoDiv.className="person-info"
           
           const fullName=[user.firstName,user.lastName].filter(Boolean).join(" ")
           const nameTag=document.createElement("h2")
           nameTag.className="person-name"
           
           const link=document.createElement("a")
           link.className="person-link"
           link.textContent=fullName
           link.href="../profile/profile.html?id="+encodeURIComponent(user.id)
           nameTag.append(link)

           const headline=document.createElement("p")
           headline.className="person-headline"
           headline.textContent=user.headline ?? ""

           const metaDiv=document.createElement("div")
           metaDiv.className="person-meta"
        
           const label=STATUS_LABELS[user.searchStatus]
           if(label){

               const badgeSpan=document.createElement("span")
               badgeSpan.className="badge"
               badgeSpan.dataset.status=user.searchStatus
               badgeSpan.textContent=label
               metaDiv.append(badgeSpan)
           }
           infoDiv.append(nameTag,headline,metaDiv)
           li.append(avatar,infoDiv)
           return li
    }


    function renderUsers(users){
           if(users.length===0){
              return
           }
           users.forEach((user)=>{
                  userList.appendChild(createUserCard(user))   
           })
    }

    function getActiveFilters(form){
          const formData=new FormData(form)
          const firstName=(formData.get("firstName") || "").toString().trim()
          const lastName=(formData.get("lastName") || "").toString().trim()
          const searchStatus=(formData.get("status") || null)
          const skillName=(formData.get("skill") || "").toString().trim()
          const headline=(formData.get("headline") || "").toString().trim()
          return {firstName,lastName,searchStatus,skillName,headline}
    }

    function buildQuery(filters){
           const params=new URLSearchParams()
           if(filters.firstName){
               params.set("firstName",filters.firstName)
           }
           if(filters.lastName){
             params.set("lastName",filters.lastName)
           }
           if(filters.searchStatus){
               params.set("searchStatus",filters.searchStatus)
           }

           if(filters.skillName){
             params.set("skillName",filters.skillName)
           }

           if(filters.headline){
             params.set("headline",filters.headline)
           }
        
           return params.toString()
    }

let activeSearchQuery=null
const searchFiltersForm=document.getElementById("people-filters")
searchFiltersForm?.addEventListener("submit",async (event)=>{
           event.preventDefault();
           const filters=getActiveFilters(searchFiltersForm)
           const query=buildQuery(filters)
           if(!query && !activeSearchQuery) return
           activeSearchQuery=query || null
           userList.replaceChildren()
           nextPage=0
           loadPeople()
    })
const clearFiltersBtn=document.getElementById("clear-btn")
clearFiltersBtn?.addEventListener("click",(event)=>{
           event.preventDefault()
        
            searchFiltersForm?.reset()
             
           nextPage=0
           activeSearchQuery=null
           userList.replaceChildren()
           loadMoreBtn.hidden=true
           loadPeople()
    })

    async function loadPeople(){
        loadMoreBtn.textContent="Loading..."
        loadMoreBtn.disabled=true
         try{ 
            const url=`/users${activeSearchQuery?"/search?"+activeSearchQuery+"&":"?"}page=${nextPage}&size=${PAGE_SIZE}`
            const data=await api.get(url) 
            const users=data.content ?? []
            if(nextPage===0 && users.length===0){
                 loadMoreBtn.hidden=true
                 showPageMessage(
                    activeSearchQuery?"No matches found":"No people yet",
                   activeSearchQuery?"Try a diffrent search":"Check again later",
                   pageMessage,
                   loadMoreBtn
                )
                 return
            }
            hidePageMessage(pageMessage)
            renderUsers(users)
            nextPage=data.number+1
             
            loadMoreBtn.hidden=data.last
            loadMoreBtn.disabled=data.last
            
            loadMoreBtn.textContent="Load more"
         }catch(error){
            loadMoreBtn.hidden=true
            showPageMessage(activeSearchQuery?"Could not perfom search":"Could not load people",error.message,pageMessage,loadMoreBtn,loadPeople)
         }finally{
              loadMoreBtn.textContent="Load more"
         }
    }
    loadMoreBtn?.addEventListener("click",loadPeople)
    loadPeople()
      
})()

