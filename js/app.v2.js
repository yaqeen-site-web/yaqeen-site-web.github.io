// ==============================================
var T={ar:{brand:"Yaqeen",nProducts:"المنتجات",nPay:"الدفع",nOrder:"اطلب الآن",h1:"توريد بالجملة يمكنك الاعتماد عليه",hp:"شركة يقين للبيع بالجملة للمحلات والشركات، وكل ما تحتاجونه من قطع الغيار والإلكترونيات وإكسسوارات الموبايل واللابتوب.",aboutT:"معلومات عنا",aboutP:"شركة يقين متخصصة في البيع بالجملة للمحلات والشركات، وتوفّر كل ما يخص قطع الغيار والإلكترونيات وإكسسوارات الموبايل واللابتوب. لطلب عرض سعر أو للاستفسار عن أي منتج، يسعدنا تواصلكم عبر واتساب.",hs:"يجري الآن تجهيز المنتجات وسيتم عرضها قريبًا. لطلبات الجملة وعروض الأسعار،",hw:"تواصلوا معنا عبر واتساب",quote:"اطلب عرض سعر",qmsg:"السلام عليكم، أرغب في الحصول على عرض سعر للمنتج التالي: ",qmsg2:"\nالمنتج: ",hmsg:"السلام عليكم، أرغب في الحصول على عرض سعر لطلبية جملة.",cta:"اطلب الآن",pTitle:"المنتجات",payTitle:"الدفع بالتحويل البنكي",oTitle:"أرسل طلبك",fName:"اسم العميل أو الشركة",fPhone:"رقم الهاتف",fAddr:"عنوان التوصيل",fNotes:"ملاحظات",oNote:"اكتب الكميات في بطاقات المنتجات ثم اضغط زر الإرسال. سيفتح واتساب ومعه رسالة الطلب جاهزة. يُرجى إرفاق إيصال التحويل البنكي.",send:"أرسل الطلب عبر واتساب",waFloat:"واتساب",soon:"السعر قريباً",min:"الحد الأدنى للطلب",qty:"الكمية",reviews:"تقييم",bankName:"البنك",holder:"اسم صاحب الحساب",account:"رقم الحساب",iban:"رقم الآيبان (IBAN)",tbd:"سيُضاف قريباً",payNote:"حوّل قيمة الطلب، ثم أرسل إيصال التحويل عبر واتساب.",none:"لم تحدد أي كمية بعد.",items:"الأصناف:",cust:"العميل",ph:"الهاتف",ad:"العنوان",nt:"ملاحظات",tot:"الإجمالي",sel:"عدد الأصناف المختارة:",sw:"English",emptyCat:"سيتم إضافة منتجات هذا القسم قريباً.",menuT:"الأقسام",menuB:"اطلب الآن",menuL:"القائمة"},
en:{brand:"Yaqeen",nProducts:"Products",nPay:"Payment",nOrder:"Order",h1:"Wholesale supply you can count on",hp:"Yaqeen is a wholesale supplier to shops and companies: spare parts, electronics, and mobile and laptop accessories.",aboutT:"About us",aboutP:"Yaqeen is a wholesale supplier to shops and companies, covering spare parts, electronics, and mobile and laptop accessories. For a price quote or any product question, contact us on WhatsApp.",hs:"Our products are being prepared and will be displayed soon. For wholesale orders and price quotes,",hw:"contact us on WhatsApp",quote:"Request a quote",qmsg:"Hello, I would like a price quote for this product: ",qmsg2:"\nProduct: ",hmsg:"Hello, I would like a price quote for a wholesale order.",cta:"Place an order",pTitle:"Products",payTitle:"Payment by bank transfer",oTitle:"Send your order",fName:"Customer or company name",fPhone:"Phone",fAddr:"Delivery address",fNotes:"Notes",oNote:"Enter quantities on the product cards, then press send. WhatsApp opens with your order ready. Please attach your bank transfer receipt.",send:"Send order on WhatsApp",waFloat:"WhatsApp",soon:"Price coming soon",min:"Minimum order",qty:"Qty",reviews:"reviews",bankName:"Bank",holder:"Account holder",account:"Account number",iban:"IBAN",tbd:"To be added",payNote:"Transfer the order total, then send the receipt on WhatsApp.",none:"No quantity entered yet.",items:"Items:",cust:"Customer",ph:"Phone",ad:"Address",nt:"Notes",tot:"Total",sel:"Items selected:",sw:"العربية",emptyCat:"Products for this section coming soon.",menuT:"Sections",menuB:"Order now",menuL:"Menu"}};
Object.assign(T.ar,EXTRA.ar);Object.assign(T.en,EXTRA.en);
var lang="ar",cat="all",qty=(function(){try{return JSON.parse(localStorage.getItem("yq_cart")||"{}")||{}}catch(e){return {}}})();
function $(i){return document.getElementById(i)}
function esc(s){return String(s).replace(/[&<>"']/g,function(c){return {"&":"&amp;","<":"&lt;",">":"&gt;",'"':"&quot;","'":"&#39;"}[c]})}
function stars(r){var f=Math.round(r),s="";for(var i=0;i<5;i++)s+=i<f?"★":"☆";return s}
function un(p,n){var u=p.unit[lang];if(lang=="ar"){var a=u.split("|");return n==1?a[0]:(n>=2&&n<=10?a[1]:a[0])}return lang=="en"&&n!=1&&u!="kg"?u+"s":u}
function render(){var t=T[lang];document.documentElement.lang=lang;document.documentElement.dir=lang=="ar"?"rtl":"ltr";
 document.querySelectorAll("[data-i]").forEach(function(e){e.textContent=t[e.getAttribute("data-i")]});
 $("grid").innerHTML=CATEGORIES.map(function(c,ci){
  var items=PRODUCTS.filter(function(p){return p.cat==c.id}).map(function(p){
  var im=p.img?"<img src='"+esc(p.img)+"' alt='"+esc(p[lang])+"' loading='lazy' referrerpolicy='no-referrer'>":"<span>"+esc(p[lang])+"</span>";
  var pr=p.price>0?(p.old>p.price?"<div class='old'>"+p.old+" "+CURRENCY+"</div>":"")+"<div class='price'>"+p.price+" "+CURRENCY+"</div>":"<div class='price'>"+t.soon+"</div>";
  var st=p.rating>0?"<div class='stars'>"+stars(p.rating)+" ("+p.count+" "+t.reviews+")</div>":"";
  return "<div class='p'><div class='img'>"+im+"<div class='tools'><button type='button' data-wish='"+p.id+"' aria-label='wishlist'>"+ic("heart")+"</button><button type='button' data-cmp='"+p.id+"' aria-label='compare'>"+ic("cmp")+"</button></div>"+(p.sample?"<span class='smp'>"+XX().sample+"</span>":"")+"</div><div class='b'><b>"+esc(p[lang])+"</b>"+st+(p.desc&&p.desc[lang]?"<div class='desc'>"+esc(p.desc[lang])+"</div>":"")+"<div class='min'>"+t.min+": "+p.min+" "+esc(un(p,p.min))+"</div><div class='qty'><span>"+t.qty+"</span><input type='number' min='0' data-q='"+p.id+"' value='"+(qty[p.id]||"")+"'></div><div class='acts'><button type='button' class='addc' data-add='"+p.id+"'>"+XX().add+"</button><a class='quote' target='_blank' rel='noopener' href='https://wa.me/"+WHATSAPP+"?text="+encodeURIComponent(t.qmsg+p[lang]+"\n("+(lang=="ar"?"شركة يقين":"Yaqeen")+")")+"'>"+t.quote+"</a></div></div></div>"}).join("");
  return "<div class='cblock' id='cat-"+c.id+"'><h3><em>"+(ci+1)+"</em>"+esc(c[lang])+"</h3>"+(items?"<div class='grid'>"+items+"</div>":"<p class='note empty'>"+t.emptyCat+"</p>")+"</div>"}).join("");
 $("spl").innerHTML=menuHTML();
 var f=function(v){return v=="__"?t.tbd:esc(v)};
 $("bank").innerHTML="<p><b>"+t.bankName+":</b> "+f(BANK.bank)+"</p><p><b>"+t.holder+":</b> "+f(BANK.holder)+"</p><p><b>"+t.account+":</b> "+f(BANK.account)+"</p><p><b>"+t.iban+":</b> "+f(BANK.iban)+"</p><p class='note'>"+t.payNote+"</p>";
 $("fwa").href="https://wa.me/"+WHATSAPP;$("hwa").href="https://wa.me/"+WHATSAPP+"?text="+encodeURIComponent(t.hmsg);$("wafloat").href="https://wa.me/"+WHATSAPP;summary();uiUpdate()}
function summary(){var n=0;for(var k in qty)if(qty[k]>0)n++;$("summary").textContent=T[lang].sel+" "+n}
function build(){var t=T[lang],L=[],tot=0;PRODUCTS.forEach(function(p){var q=qty[p.id]||0;if(q>0){L.push("- "+p[lang]+" × "+q+" "+un(p,q)+(p.price>0?" @ "+p.price+" "+CURRENCY:""));tot+=q*p.price}});
 if(!L.length)return null;var g=function(i){return $(i).value.trim()};
 return t.cust+": "+g("name")+"\n"+t.ph+": "+g("phone")+"\n"+t.ad+": "+g("addr")+"\n\n"+t.items+"\n"+L.join("\n")+(tot>0?"\n\n"+t.tot+": "+tot+" "+CURRENCY:"")+(g("notes")?"\n\n"+t.nt+": "+g("notes"):"")}
document.addEventListener("input",function(e){var q=e.target.getAttribute&&e.target.getAttribute("data-q");if(q){qty[q]=Math.max(0,parseInt(e.target.value||"0",10)||0);summary()}});
document.addEventListener("click",function(e){var c=e.target.getAttribute&&e.target.getAttribute("data-c");if(c){cat=c;render()}});


function orderNo(){var d=new Date(),p=function(n){return (n<10?"0":"")+n};return "YQ-"+String(d.getFullYear()).slice(2)+p(d.getMonth()+1)+p(d.getDate())+"-"+(Math.floor(Math.random()*9000)+1000)}
function showOrderErr(m,id){$("oerr").textContent=m||"";if(id){$(id).focus()}}
$("send").addEventListener("click",function(e){e.preventDefault();var t=T[lang],g=function(i){return $(i).value.trim()};
 showOrderErr("");
 if(!cartIds().length&&!Object.keys(qty).some(function(k){return qty[k]>0})){showOrderErr(t.none);return}
 if(g("name").length<2){showOrderErr(t.eName,"name");return}
 if(g("phone").replace(/\D/g,"").length<8){showOrderErr(t.ePhone,"phone");return}
 var no=orderNo(),m=build();if(!m)return;m=t.oPrefix+": "+no+"\n"+m;
 var url="https://wa.me/"+WHATSAPP+"?text="+encodeURIComponent(m);
 $("onum").textContent=no;$("okmsg").textContent=m;$("okwa").href=url;$("okmail").textContent=t.okMailWait;
 $("oform").hidden=true;$("okc").hidden=false;$("okc").scrollIntoView({behavior:"smooth",block:"center"});
 window.open(url,"_blank","noopener");
 var done=function(ok){$("okmail").textContent=ok?t.okMailOk:t.okMailNo};
 try{fetch("https://formsubmit.co/ajax/"+ORDER_EMAIL,{method:"POST",headers:{"Content-Type":"application/json","Accept":"application/json"},body:JSON.stringify({_subject:"طلب جديد "+no+" من Yaqeen",_captcha:"false",_template:"table",order_number:no,name:g("name"),phone:g("phone"),address:g("addr"),notes:g("notes"),order:m})}).then(function(r){return r.json()}).then(function(j){done(j&&(j.success===true||j.success==="true"))}).catch(function(){done(false)})}catch(x){done(false)}
 qty={};uiUpdate();render()});
$("oform").addEventListener("submit",function(e){e.preventDefault();$("send").click()});
$("oknew").addEventListener("click",function(){$("okc").hidden=true;$("oform").hidden=false;["name","phone","addr","notes"].forEach(function(i){$(i).value=""})});
/* ===== cart / wishlist / compare / menu / search ===== */
var X={ar:{home:"الرئيسية",secs:"الأقسام",about:"معلومات عنا",contact:"اتصل بنا",cart:"عرض سلة الطلبات",wish:"قائمة الأمنيات",cmp:"مقارنة",add:"أضف إلى سلة الطلبات",added:"تمت الإضافة إلى سلة الطلبات",cartT:"سلة الطلبات",wishT:"قائمة الأمنيات",cmpT:"مقارنة المنتجات",emptyC:"سلة الطلبات فارغة. أضف منتجات من الأقسام ثم اطلب عرض السعر.",emptyW:"لا توجد منتجات في قائمة الأمنيات.",emptyM:"اختر منتجين أو أكثر للمقارنة بينها (حتى 4 منتجات).",rfq:"اطلب عرض سعر عبر واتساب",rm:"حذف",w2c:"أضف للسلة",search:"ابحث عن منتج",nores:"لا توجد منتجات مطابقة.",sample:"عينة",catL:"القسم",minL:"الحد الأدنى للطلب",unitL:"الوحدة",cmax:"يمكن مقارنة 4 منتجات كحد أقصى",msg:"السلام عليكم، أرغب في الحصول على عرض سعر للمنتجات التالية:",bye:"شكرًا لكم، (شركة يقين)",items:"منتج"},
en:{home:"Home",secs:"Sections",about:"About us",contact:"Contact us",cart:"View order cart",wish:"Wishlist",cmp:"Compare",add:"Add to order cart",added:"Added to the order cart",cartT:"Order cart",wishT:"Wishlist",cmpT:"Compare products",emptyC:"Your order cart is empty. Add products, then request a quote.",emptyW:"No products in your wishlist.",emptyM:"Pick two or more products to compare (up to 4).",rfq:"Request a quote on WhatsApp",rm:"Remove",w2c:"Add to cart",search:"Search products",nores:"No matching products.",sample:"Sample",catL:"Section",minL:"Minimum order",unitL:"Unit",cmax:"You can compare up to 4 products",msg:"Hello, I would like a price quote for these products:",bye:"Thank you, (Yaqeen)",items:"items"}};
function XX(){return X[lang]||X.ar}
var IC={cart:"<path d='M6 7h12l-1 13H7L6 7z'/><path d='M9 7a3 3 0 016 0'/>",heart:"<path d='M12 20s-7-4.4-7-10a4 4 0 017-2.5A4 4 0 0119 10c0 5.6-7 10-7 10z'/>",cmp:"<path d='M7 4v16M7 4L4 7m3-3l3 3M17 20V4m0 16l-3-3m3 3l3-3'/>",search:"<circle cx='11' cy='11' r='6'/><path d='M20 20l-4.5-4.5'/>",home:"<path d='M4 11l8-7 8 7M6 10v10h12V10'/>",grid:"<rect x='4' y='4' width='6' height='6'/><rect x='14' y='4' width='6' height='6'/><rect x='4' y='14' width='6' height='6'/><rect x='14' y='14' width='6' height='6'/>",info:"<circle cx='12' cy='12' r='8'/><path d='M12 11v5M12 8h.01'/>",phone:"<path d='M5 4h4l2 5-2.5 1.5a11 11 0 005 5L15 13l5 2v4a1 1 0 01-1 1A16 16 0 014 5a1 1 0 011-1z'/>"};
function ic(n){return "<svg viewBox='0 0 24 24' fill='none' stroke='currentColor' stroke-width='1.6' stroke-linecap='round' stroke-linejoin='round' aria-hidden='true'>"+IC[n]+"</svg>"}
function lsGet(k,d){try{return JSON.parse(localStorage.getItem(k)||"null")||d}catch(e){return d}}
function lsSet(k,v){try{localStorage.setItem(k,JSON.stringify(v))}catch(e){}}
var wish=lsGet("yq_wish",[]),cmpl=lsGet("yq_cmp",[]),query="";
function prod(id){for(var i=0;i<PRODUCTS.length;i++)if(PRODUCTS[i].id==id)return PRODUCTS[i]}
function catName(id){for(var i=0;i<CATEGORIES.length;i++)if(CATEGORIES[i].id==id)return CATEGORIES[i][lang]||CATEGORIES[i].ar;return ""}
function cartIds(){return Object.keys(qty).filter(function(k){return qty[k]>0&&prod(k)})}
function saveCart(){lsSet("yq_cart",qty)}
function menuHTML(){var x=XX(),n=0,s="";function a(h,i,l,extra){return "<a href='"+h+"' style='--i:"+(n++)+"' "+(extra||"")+"><em>"+ic(i)+"</em><span>"+l+"</span><i>&#8249;</i></a>"}
 s+=a("#","home",x.home);
 s+="<a href='#' style='--i:"+(n++)+"' data-sub='1' aria-expanded='false'><em>"+ic("grid")+"</em><span>"+x.secs+"</span><i class='car'>&#8249;</i></a><div class='sub' id='subm'>"+CATEGORIES.map(function(c,ci){return "<a href='#cat-"+c.id+"' style='--i:"+(n++)+"'><em>"+(ci+1)+"</em><span>"+esc(c[lang]||c.ar)+"</span></a>"}).join("")+"</div>";
 s+=a("#about","info",x.about);
 s+=a(waLink(""),"phone",x.contact,"target='_blank' rel='noopener'");
 s+="<hr class='sep'>";
 s+=a("#","cart",x.cart+" <b class='cnt' data-cnt='cart'>0</b>","data-act='cart'");
 s+=a("#","heart",x.wish+" <b class='cnt' data-cnt='wish'>0</b>","data-act='wish'");
 s+=a("#","cmp",x.cmp+" <b class='cnt' data-cnt='cmp'>0</b>","data-act='cmp'");
 return s}
function waLink(t){return "https://wa.me/"+WHATSAPP+(t?"?text="+encodeURIComponent(t):"")}
function cartMsg(){var x=XX(),L=cartIds().map(function(k,i){var p=prod(k),q=qty[k];return (i+1)+". "+p[lang]+" × "+q+" "+un(p,q)});return x.msg+"\n\n"+L.join("\n")+"\n\n"+x.bye}
function toast(t){var e=$("toast");e.textContent=t;e.classList.add("show");clearTimeout(toast.t);toast.t=setTimeout(function(){e.classList.remove("show")},1800)}
var pnMode="";
function pnOpen(m){pnMode=m;$("pn").classList.add("open");$("ov2").classList.add("open");$("pn").setAttribute("aria-hidden","false");document.body.classList.add("lock");pnRender()}
function pnClose(){pnMode="";$("pn").classList.remove("open");$("ov2").classList.remove("open");$("pn").setAttribute("aria-hidden","true");document.body.classList.remove("lock")}
function thumb(p){return p.img?"<img src='"+esc(p.img)+"' alt=''>":"<span class='th'>"+ic("grid")+"</span>"}
function pnRender(){if(!pnMode)return;var x=XX(),h="",f="",t="";
 if(pnMode=="cart"){t=x.cartT;var ids=cartIds();
  h=ids.length?ids.map(function(k){var p=prod(k),q=qty[k];return "<div class='li'>"+thumb(p)+"<div class='lt'><b>"+esc(p[lang])+"</b><small>"+x.minL+": "+p.min+" "+esc(un(p,p.min))+"</small><div class='qc'><button type='button' data-dec='"+k+"' aria-label='-'>&minus;</button><input type='number' min='1' value='"+q+"' data-setq='"+k+"'><button type='button' data-inc='"+k+"' aria-label='+'>+</button><span>"+esc(un(p,q))+"</span></div></div><button type='button' class='rm' data-rm='"+k+"' aria-label='"+x.rm+"'>&times;</button></div>"}).join(""):"<p class='emp'>"+x.emptyC+"</p>";
  f=ids.length?"<a class='btn rfq' href='#order' data-pclose='1'>"+(T[lang].chk)+"</a><a class='btn rfq' target='_blank' rel='noopener' href='"+waLink(cartMsg())+"'>"+x.rfq+"</a>":""}
 else if(pnMode=="wish"){t=x.wishT;
  h=wish.length?wish.filter(prod).map(function(k){var p=prod(k);return "<div class='li'>"+thumb(p)+"<div class='lt'><b>"+esc(p[lang])+"</b><small>"+esc(catName(p.cat))+"</small><button type='button' class='sm' data-w2c='"+k+"'>"+x.w2c+"</button></div><button type='button' class='rm' data-rmw='"+k+"' aria-label='"+x.rm+"'>&times;</button></div>"}).join(""):"<p class='emp'>"+x.emptyW+"</p>"}
 else{t=x.cmpT;
  h=cmpl.length?"<div class='cmpg'>"+cmpl.filter(prod).map(function(k){var p=prod(k);return "<div class='cc'><button type='button' class='rm' data-rmc='"+k+"' aria-label='"+x.rm+"'>&times;</button>"+thumb(p)+"<b>"+esc(p[lang])+"</b><dl><dt>"+x.catL+"</dt><dd>"+esc(catName(p.cat))+"</dd><dt>"+x.minL+"</dt><dd>"+p.min+" "+esc(un(p,p.min))+"</dd><dt>"+x.unitL+"</dt><dd>"+esc(un(p,1))+"</dd>"+(p.desc&&p.desc[lang]?"<dt>&nbsp;</dt><dd>"+esc(p.desc[lang])+"</dd>":"")+"</dl><button type='button' class='sm' data-w2c='"+k+"'>"+x.w2c+"</button></div>"}).join("")+"</div>":"<p class='emp'>"+x.emptyM+"</p>"}
 $("pnt").textContent=t;$("pnb").innerHTML=h;$("pnf").innerHTML=f}
function applySearch(){var q=query.trim().toLowerCase(),shown=0;document.querySelectorAll("#grid .cblock").forEach(function(b){var any=0;b.querySelectorAll(".p").forEach(function(c){var m=!q||c.textContent.toLowerCase().indexOf(q)>-1;c.style.display=m?"":"none";if(m)any++});var em=b.querySelector(".empty");if(em)em.style.display=q?"none":"";b.style.display=(q&&!any)?"none":"";shown+=any});
 var nr=$("nores");nr.textContent=XX().nores;nr.style.display=(q&&!shown)?"block":"none"}
function uiUpdate(){saveCart();lsSet("yq_wish",wish);lsSet("yq_cmp",cmpl);var n=cartIds().length;
 document.querySelectorAll("[data-cnt=cart],.cartb .bd").forEach(function(e){e.textContent=n;e.classList.toggle("on",n>0)});
 document.querySelectorAll("[data-cnt=wish]").forEach(function(e){e.textContent=wish.length;e.classList.toggle("on",wish.length>0)});
 document.querySelectorAll("[data-cnt=cmp]").forEach(function(e){e.textContent=cmpl.length;e.classList.toggle("on",cmpl.length>0)});
 document.querySelectorAll("[data-wish]").forEach(function(b){b.classList.toggle("on",wish.indexOf(+b.getAttribute("data-wish"))>-1)});
 document.querySelectorAll("[data-cmp]").forEach(function(b){b.classList.toggle("on",cmpl.indexOf(+b.getAttribute("data-cmp"))>-1)});
 $("sq").placeholder=XX().search;applySearch();pnRender()}
function addCart(id){var p=prod(id);if(!p)return;qty[id]=(qty[id]||0)+(qty[id]>0?0:p.min||1);if(qty[id]<1)qty[id]=1;uiUpdate();toast(XX().added)}
function tog(arr,id,max){var i=arr.indexOf(id);if(i>-1)arr.splice(i,1);else{if(max&&arr.length>=max){toast(XX().cmax);return}arr.push(id)}uiUpdate()}
document.addEventListener("click",function(e){var t=e.target.closest&&e.target.closest("[data-add],[data-wish],[data-cmp],[data-act],[data-rm],[data-inc],[data-dec],[data-w2c],[data-rmw],[data-rmc],[data-pclose],[data-sbclose]");if(!t)return;
 var g=function(k){var v=t.getAttribute(k);return v===null?null:+v};
 if(t.hasAttribute("data-add")){addCart(g("data-add"));return}
 if(t.hasAttribute("data-wish")){tog(wish,g("data-wish"));return}
 if(t.hasAttribute("data-cmp")){tog(cmpl,g("data-cmp"),4);return}
 if(t.hasAttribute("data-act")){e.preventDefault();var a=t.getAttribute("data-act");if(a=="search"){var sb=$("sb");sb.classList.toggle("open");if(sb.classList.contains("open"))$("sq").focus();return}pnOpen(a);return}
 if(t.hasAttribute("data-rm")){delete qty[g("data-rm")];uiUpdate();return}
 if(t.hasAttribute("data-inc")){var k=g("data-inc");qty[k]=(qty[k]||0)+1;uiUpdate();return}
 if(t.hasAttribute("data-dec")){var k2=g("data-dec");qty[k2]=(qty[k2]||1)-1;if(qty[k2]<1)delete qty[k2];uiUpdate();return}
 if(t.hasAttribute("data-w2c")){addCart(g("data-w2c"));return}
 if(t.hasAttribute("data-rmw")){tog(wish,g("data-rmw"));return}
 if(t.hasAttribute("data-rmc")){tog(cmpl,g("data-rmc"));return}
 if(t.hasAttribute("data-pclose")){pnClose();return}
 if(t.hasAttribute("data-sbclose")){$("sb").classList.remove("open");query="";$("sq").value="";applySearch()}
});
document.addEventListener("change",function(e){var k=e.target.getAttribute&&e.target.getAttribute("data-setq");if(k){var v=parseInt(e.target.value,10);if(v>0)qty[k]=v;else delete qty[k];uiUpdate()}});
document.addEventListener("keydown",function(e){if(e.key==="Escape"){if(pnMode)pnClose();$("sb").classList.remove("open")}});
$("ov2").addEventListener("click",pnClose);
$("sq").addEventListener("input",function(){query=this.value;applySearch();if(query.trim())$("products").scrollIntoView({behavior:"smooth",block:"start"})});
$("spl").addEventListener("click",function(e){var s=e.target.closest("[data-sub]");if(s){e.preventDefault();e.stopPropagation();var o=$("subm").classList.toggle("open");s.setAttribute("aria-expanded",o);s.classList.toggle("open",o)}});

render();
