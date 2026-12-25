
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
    
    const personLoadingTemplate=document.getElementById("person-skeleton-template")
    function createLoadingCard(){
          return personLoadingTemplate.content.firstElementChild.cloneNode(true)   
    }
    const personTemplate=document.getElementById("person-card-template")
    function createUserCard(user){
           //users are an unordered list of lists and each user is a list
           //the list holding the user card
           const li=personTemplate.content.firstElementChild.cloneNode(true)
           
           //person info
           const infoDiv=li.querySelector(".person-info")
          
           const fullName=[user.firstName,user.lastName].filter(Boolean).join(" ")

           const link=infoDiv.querySelector(".person-link")
            
           link.textContent=fullName
           link.href="../profile/profile.html?id="+encodeURIComponent(user.id)
           
           const headline=infoDiv.querySelector(".person-headline")
           headline.textContent=user.headline ?? ""

           const metaDiv=document.createElement("div")
           metaDiv.className="person-meta"
        
           const label=STATUS_LABELS[user.searchStatus]
           if(label){

               const badgeSpan=li.querySelector(".badge-status")
               badgeSpan.dataset.status=user.searchStatus
               badgeSpan.textContent=label
               badgeSpan.hidden=false
           }
           return li
    }


    function renderUsers(users){
           if(users.length===0){
              return
           }
           const cards=users.map((user)=>createUserCard(user))
           userList.append(...cards)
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
        const timeoutId=setTimeout(()=>{
            let skeletons=[]
            for(let i=0;i<PAGE_SIZE;i++){
                  skeletons.push(createLoadingCard())
            }
            userList.append(...skeletons)
        },100)
        loadMoreBtn.textContent="Loading..."
        loadMoreBtn.disabled=true
         try{ 
            const url=`/users${activeSearchQuery?"/search?"+activeSearchQuery+"&":"?"}page=${nextPage}&size=${PAGE_SIZE}`
            const data=await api.get(url) 
            const users=data.content ?? []
            if(nextPage===0 && users.length===0){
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
            showPageMessage(activeSearchQuery?"Could not perfom search":"Could not load people",error.message,pageMessage,loadMoreBtn,loadPeople)
         }finally{
              clearTimeout(timeoutId)
              skeletons.forEach((skeleton)=>skeleton.remove())
              loadMoreBtn.textContent="Load more"
         }
    }
    loadMoreBtn?.addEventListener("click",loadPeople)
    loadPeople()
      
})()

