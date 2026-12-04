/* ===== Yaqeen checkout page (v2) ===== */
(function(){
var LS_CART="yq_cart",LS_LANG="yq_lang";
var T={
ar:{back:"رجوع للمتجر",title:"إتمام الطلب",st1:"السلة",st2:"البيانات",st3:"التأكيد",
 cartT:"ملخص الطلب",formT:"بيانات التوصيل",
 fName:"اسم العميل أو الشركة",fPhone:"رقم الهاتف (واتساب)",fMail:"البريد الإلكتروني (اختياري)",
 fAddr:"عنوان التوصيل بالتفصيل",fNotes:"ملاحظات على الطلب (اختياري)",
 oNote:"الأسعار مش منشورة على الموقع. بعد ما نستلم الطلب، بنرد عليك بالسعر والتوفر على واتساب أو الإيميل.",
 send:"إرسال الطلب",emptyT:"سلة الطلبات فاضية. اختار منتجاتك الأول وبعدين ارجع هنا.",
 browse:"تصفح المنتجات",cnt:"عدد الأصناف: ",item:"صنف",minL:"الحد الأدنى",rm:"حذف",
 eName:"اكتب اسم العميل أو الشركة.",ePhone:"اكتب رقم هاتف صحيح.",eAddr:"اكتب عنوان التوصيل.",
 eCart:"مفيش أصناف في الطلب.",
 okT:"تم تسجيل طلبك",okNum:"رقم الطلب:",okP1:"الخطوة الأخيرة: اضغط الزر الأخضر وابعت الرسالة على واتساب عشان نستلم الطلب بسرعة.",
 okWa:"إرسال الطلب على واتساب",backShop:"رجوع للمتجر",copy:"نسخ نص الطلب",copied:"تم النسخ",
 mailOk:"وصلتنا نسخة من الطلب على الإيميل كمان.",mailNo:"نسخة الإيميل ما اتبعتتش. مش مشكلة: ابعت الرسالة على واتساب وهنستلم الطلب.",
 mailWait:"بنبعت نسخة على الإيميل...",oPrefix:"طلب جديد",cust:"العميل",ph:"الهاتف",ad:"العنوان",nt:"ملاحظات",em:"الإيميل",
 itemsH:"الأصناف:",qtyL:"الكمية"},
en:{back:"Back to shop",title:"Checkout",st1:"Cart",st2:"Details",st3:"Done",
 cartT:"Order summary",formT:"Delivery details",
 fName:"Customer or company name",fPhone:"Phone (WhatsApp)",fMail:"Email (optional)",
 fAddr:"Full delivery address",fNotes:"Order notes (optional)",
 oNote:"Prices are not published on the site. Once we receive your order we reply with the price and availability on WhatsApp or email.",
 send:"Send order",emptyT:"Your order cart is empty. Pick your products first, then come back here.",
 browse:"Browse products",cnt:"Items: ",item:"items",minL:"Minimum",rm:"Remove",
 eName:"Please enter the customer or company name.",ePhone:"Please enter a valid phone number.",eAddr:"Please enter the delivery address.",
 eCart:"There are no items in the order.",
 okT:"Your order is placed",okNum:"Order number:",okP1:"Last step: press the green button and send the message on WhatsApp so we receive the order right away.",
 okWa:"Send the order on WhatsApp",backShop:"Back to shop",copy:"Copy order text",copied:"Copied",
 mailOk:"A copy of the order also reached our email.",mailNo:"The email copy could not be sent. No problem: send the WhatsApp message and we will receive the order.",
 mailWait:"Sending an email copy...",oPrefix:"New order",cust:"Customer",ph:"Phone",ad:"Address",nt:"Notes",em:"Email",
 itemsH:"Items:",qtyL:"Qty"}};

function ls(k,d){try{var v=JSON.parse(localStorage.getItem(k)||"null");return v||d}catch(e){return d}}
function lss(k,v){try{localStorage.setItem(k,JSON.stringify(v))}catch(e){}}
var lang=(function(){try{return localStorage.getItem(LS_LANG)==="en"?"en":"ar"}catch(e){return "ar"}})();
var qty=ls(LS_CART,{});
function t(k){return T[lang][k]}
function $(i){return document.getElementById(i)}
function esc(s){return String(s).replace(/[&<>"']/g,function(c){return {"&":"&amp;","<":"&lt;",">":"&gt;",'"':"&quot;","'":"&#39;"}[c]})}
function prod(id){for(var i=0;i<PRODUCTS.length;i++)if(String(PRODUCTS[i].id)===String(id))return PRODUCTS[i];return null}
function un(p,n){var u=(p.unit&&(p.unit[lang]||p.unit.ar))||"";if(lang=="ar"){var a=u.split("|");return n==1?a[0]:(n>=2&&n<=10?(a[1]||a[0]):a[0])}return n!=1&&u!="kg"?u+"s":u}
function ids(){return Object.keys(qty).filter(function(k){return qty[k]>0&&prod(k)})}
function save(){lss(LS_CART,qty)}
function paint(){
 var x=T[lang],list=ids(),h="";
 document.documentElement.lang=lang;document.documentElement.dir=lang=="ar"?"rtl":"ltr";
 document.querySelectorAll("[data-i]").forEach(function(e){e.textContent=x[e.getAttribute("data-i")]});
 $("lang").textContent=lang=="ar"?"English":"العربية";
 h=list.map(function(k){var p=prod(k),q=qty[k];
  var nm=p[lang]||p.ar;
  return "<div class='ci'><div class='cin'><b>"+esc(nm)+"</b><small>"+x.minL+": "+p.min+" "+esc(un(p,p.min))+"</small></div>"+
   "<div class='ciq'><button type='button' data-dec='"+k+"' aria-label='-'>−</button><input type='number' min='1' value='"+q+"' data-setq='"+k+"' aria-label='"+x.qtyL+"'><button type='button' data-inc='"+k+"' aria-label='+'>+</button><span class='ciu'>"+esc(un(p,q))+"</span></div>"+
   "<button type='button' class='cirm' data-rm='"+k+"' aria-label='"+x.rm+"'>&times;</button></div>"}).join("");
 $("items").innerHTML=h;
 $("empty").hidden=list.length>0;
 $("cnt").textContent=x.cnt+list.length;
 $("form").style.display=list.length?"":"none";
 $("steps").children[0].classList.toggle("on",true);
 save();
}
function orderNo(){var d=new Date(),p=function(n){return (n<10?"0":"")+n};return "YQ-"+String(d.getFullYear()).slice(2)+p(d.getMonth()+1)+p(d.getDate())+"-"+(Math.floor(Math.random()*9000)+1000)}
function val(i){return $(i).value.trim()}
function build(no){
 var x=T[lang],L=ids().map(function(k,i){var p=prod(k),q=qty[k];return (i+1)+") "+(p[lang]||p.ar)+" × "+q+" "+un(p,q)});
 var s=x.oPrefix+" — "+no+"\n\n"+x.cust+": "+val("name")+"\n"+x.ph+": "+val("phone")+"\n"+x.ad+": "+val("addr");
 if(val("mail"))s+="\n"+x.em+": "+val("mail");
 s+="\n\n"+x.itemsH+"\n"+L.join("\n");
 if(val("notes"))s+="\n\n"+x.nt+": "+val("notes");
 return s;
}
function err(m){$("err").textContent=m||""}
document.addEventListener("click",function(e){
 var b=e.target.closest?e.target.closest("[data-inc],[data-dec],[data-rm]"):null;if(!b)return;
 var k=b.getAttribute("data-inc")||b.getAttribute("data-dec")||b.getAttribute("data-rm");
 if(b.hasAttribute("data-inc"))qty[k]=(qty[k]||1)+1;
 else if(b.hasAttribute("data-dec")){qty[k]=(qty[k]||1)-1;if(qty[k]<1)delete qty[k];}
 else delete qty[k];
 paint();
});
document.addEventListener("change",function(e){
 var k=e.target.getAttribute&&e.target.getAttribute("data-setq");if(!k)return;
 var v=parseInt(e.target.value,10);if(v>0)qty[k]=v;else delete qty[k];paint();
});
$("lang").addEventListener("click",function(){lang=lang=="ar"?"en":"ar";try{localStorage.setItem(LS_LANG,lang)}catch(e){}paint()});
$("form").addEventListener("submit",function(e){
 e.preventDefault();err("");
 var no=orderNo();
 if(!ids().length){err(t("eCart"));return}
 if(val("name").length<2){err(t("eName"));$("name").focus();return}
 if(val("phone").replace(/\D/g,"").length<8){err(t("ePhone"));$("phone").focus();return}
 if(val("addr").length<5){err(t("eAddr"));$("addr").focus();return}
 var msg=build(no),url="https://wa.me/"+WHATSAPP+"?text="+encodeURIComponent(msg);
 $("onum").textContent=no;$("omsg").textContent=msg;$("okwa").href=url;$("mailst").textContent=(typeof ORDER_ENDPOINT==="string"&&ORDER_ENDPOINT)?t("mailWait"):"";
 $("view").hidden=true;$("ok").hidden=false;$("ok").scrollIntoView({behavior:"smooth",block:"center"});
 $("steps").children[1].classList.remove("on");$("steps").children[2].classList.add("on");
 try{window.open(url,"_blank","noopener")}catch(x){}
 if(typeof ORDER_ENDPOINT==="string"&&ORDER_ENDPOINT){
  var done=function(ok){$("mailst").textContent=ok?t("mailOk"):t("mailNo")};
  try{
   var ctrl=("AbortController" in window)?new AbortController():null;
   if(ctrl)setTimeout(function(){ctrl.abort()},20000);
   var body={_subject:"طلب جديد "+no+" — Yaqeen",_template:"table",_captcha:"false",
    order_number:no,customer:val("name"),phone:val("phone"),email:val("mail"),address:val("addr"),notes:val("notes"),order:msg};
   if(val("mail"))body._replyto=val("mail");
   fetch(ORDER_ENDPOINT,{method:"POST",headers:{"Content-Type":"application/json","Accept":"application/json"},body:JSON.stringify(body),signal:ctrl?ctrl.signal:undefined})
    .then(function(r){return r.json()})
    .then(function(j){done(j&&(j.success===true||j.success==="true"))})
    .catch(function(){done(false)});
  }catch(x){done(false)}
 }
 qty={};save();
});
$("copy").addEventListener("click",function(){
 var txt=$("omsg").textContent;
 var ok=function(){$("copy").textContent=t("copied");setTimeout(function(){$("copy").textContent=t("copy")},2000)};
 if(navigator.clipboard&&navigator.clipboard.writeText){navigator.clipboard.writeText(txt).then(ok).catch(ok)}
 else{var a=document.createElement("textarea");a.value=txt;document.body.appendChild(a);a.select();try{document.execCommand("copy")}catch(e){}document.body.removeChild(a);ok()}
});
paint();
})();
