/* ===== Yaqeen quote tool (internal, v1) ===== */
(function(){
var LS_PRICES="yq_prices";
var MONTHS=["يناير","فبراير","مارس","أبريل","مايو","يونيو","يوليو","أغسطس","سبتمبر","أكتوبر","نوفمبر","ديسمبر"];
function $(i){return document.getElementById(i)}
function esc(s){return String(s).replace(/[&<>"']/g,function(c){return {"&":"&amp;","<":"&lt;",">":"&gt;",'"':"&quot;","'":"&#39;"}[c]})}
function ls(k,d){try{var v=JSON.parse(localStorage.getItem(k)||"null");return v||d}catch(e){return d}}
function lss(k,v){try{localStorage.setItem(k,JSON.stringify(v))}catch(e){}}
var prices=ls(LS_PRICES,{});
var rows=[];
function prod(id){for(var i=0;i<PRODUCTS.length;i++)if(String(PRODUCTS[i].id)===String(id))return PRODUCTS[i];return null}
function nm(p){return p.ar||p.en||("منتج "+p.id)}
function unitOf(p,n){var u=(p.unit&&(p.unit.ar||p.unit.en))||"قطعة";var a=u.split("|");return n==1?a[0]:(n>=2&&n<=10?(a[1]||a[0]):a[0])}
function norm(s){return String(s||"").toLowerCase().replace(/[أإآ]/g,"ا").replace(/ى/g,"ي").replace(/ة/g,"ه").replace(/[\s\-_.,()/\\]+/g,"").trim()}
function findProd(text){
 var t=norm(text),i,p;
 for(i=0;i<PRODUCTS.length;i++){p=PRODUCTS[i];if(norm(p.ar)===t||norm(p.en)===t)return p}
 for(i=0;i<PRODUCTS.length;i++){p=PRODUCTS[i];var a=norm(p.ar),b=norm(p.en);if(a&&(a.indexOf(t)>-1||t.indexOf(a)>-1)&&t.length>6)return p;if(b&&(b.indexOf(t)>-1||t.indexOf(b)>-1)&&t.length>6)return p}
 return null;
}
function addRow(id,qty,price){
 for(var i=0;i<rows.length;i++)if(String(rows[i].id)===String(id)){rows[i].qty+=qty||0;if(price!=null)rows[i].price=price;return}
 rows.push({id:id,qty:qty||1,price:(price!=null?price:(prices[id]!=null?prices[id]:""))});
}
function total(){var s=0;rows.forEach(function(r){var p=parseFloat(r.price);if(p>0)s+=p*(r.qty||0)});return s}
function fmt(n){return (Math.round(n*100)/100).toLocaleString("en-US")}
function paint(){
 var h=rows.map(function(r,i){var p=prod(r.id);if(!p)return "";
  return "<tr><td class='nm'>"+esc(nm(p))+"</td>"+
   "<td><input type='number' min='1' value='"+r.qty+"' data-q='"+i+"' aria-label='qty'></td>"+
   "<td><input type='number' min='0' step='0.5' value='"+(r.price===""?"":r.price)+"' data-p='"+i+"' placeholder='0' aria-label='price'></td>"+
   "<td>"+(parseFloat(r.price)>0?fmt(parseFloat(r.price)*r.qty)+" ج.م":"—")+"</td>"+
   "<td><button type='button' class='rm' data-r='"+i+"' aria-label='حذف'>&times;</button></td></tr>"}).join("");
 $("rows").innerHTML=h||"<tr><td colspan='5' class='note'>مفيش أصناف. الصق طلب العميل فوق أو أضف صنف من البحث.</td></tr>";
 $("tot").textContent="الإجمالي: "+fmt(total())+" ج.م";
 $("prev").textContent=build();
 var wa=$("wa"),ph=normPhone($("cphone").value),txt=build();
 wa.href="https://wa.me/"+(ph||"")+"?text="+encodeURIComponent(txt);
 $("mail").href="mailto:"+encodeURIComponent($("cmail").value||"")+"?subject="+encodeURIComponent("عرض سعر من شركة يقين للتجارة والتوزيع")+"&body="+encodeURIComponent(txt);
 var miss=rows.filter(function(r){return !(parseFloat(r.price)>0)}).length;
 $("saved").textContent=(Object.keys(prices).length?("محفوظ على الجهاز: "+Object.keys(prices).length+" سعر."):"لسه مفيش أسعار محفوظة.")+(miss?(" فيه "+miss+" صنف من غير سعر."):"");
}
function normPhone(v){
 var d=String(v||"").replace(/\D/g,"");
 if(d.indexOf("00")===0)d=d.slice(2);
 if(d.length===11&&d.charAt(0)==="0")d="20"+d.slice(1);
 else if(d.length===10&&d.charAt(0)==="1")d="20"+d;
 return d;
}
function today(){var d=new Date();return d.getDate()+" "+MONTHS[d.getMonth()]+" "+d.getFullYear()}
function build(){
 var name=$("cname").value.trim(),out=[];
 out.push("شركة يقين للتجارة والتوزيع");
 out.push("عرض سعر — "+today());
 out.push("");
 if(name)out.push("السيد/ "+name+"، تحية طيبة.");
 else out.push("تحية طيبة،");
 out.push("");
 out.push("الأصناف:");
 var n=0;
 rows.forEach(function(r){var p=prod(r.id);if(!p)return;
  var pr=parseFloat(r.price);n++;
  var line=n+") "+nm(p)+" — "+r.qty+" "+unitOf(p,r.qty)+" × "+(pr>0?fmt(pr)+" ج.م":"—")+(pr>0?(" = "+fmt(pr*r.qty)+" ج.م"):"");
  out.push(line)});
 if(!n)out.push("—");
 out.push("");
 out.push("الإجمالي: "+fmt(total())+" ج.م");
 out.push("");
 out.push("الأسعار سارية 7 أيام من تاريخ العرض، والطلب يتأكد بعد التحويل البنكي وتأكيد التوفر.");
 out.push("للاستفسار والطلب: واتساب 01273474911 — yaqeen.orders@outlook.com");
 return out.join("\n");
}
/* --- events --- */
document.addEventListener("click",function(e){
 var b=e.target.closest?e.target.closest("[data-r]"):null;if(!b)return;
 rows.splice(parseInt(b.getAttribute("data-r"),10),1);paint();
});
document.addEventListener("input",function(e){
 var t=e.target,g=t.getAttribute("data-q"),p=t.getAttribute("data-p");
 if(g!=null){rows[+g].qty=Math.max(1,parseInt(t.value,10)||1);var r=t.closest("tr");if(r)r.children[3].textContent=(parseFloat(rows[+g].price)>0?fmt(parseFloat(rows[+g].price)*rows[+g].qty)+" ج.م":"—");$("tot").textContent="الإجمالي: "+fmt(total())+" ج.م";$("prev").textContent=build();return}
 if(p!=null){rows[+p].price=t.value===""?"":parseFloat(t.value);var r2=t.closest("tr");if(r2)r2.children[3].textContent=(parseFloat(rows[+p].price)>0?fmt(parseFloat(rows[+p].price)*rows[+p].qty)+" ج.م":"—");$("tot").textContent="الإجمالي: "+fmt(total())+" ج.م";$("prev").textContent=build();return}
 if(t.id==="cname"||t.id==="cphone"||t.id==="cmail"){var txt=build();$("prev").textContent=txt;$("wa").href="https://wa.me/"+(normPhone($("cphone").value)||"")+"?text="+encodeURIComponent(txt);$("mail").href="mailto:"+encodeURIComponent($("cmail").value||"")+"?subject="+encodeURIComponent("عرض سعر من شركة يقين للتجارة والتوزيع")+"&body="+encodeURIComponent(txt)}
});
$("parse").addEventListener("click",function(){
 var txt=$("paste").value,msg=[],found=0,missed=[];
 var m;
 if((m=txt.match(/(?:العميل|Customer)\s*:\s*([^\n]+)/i)))$("cname").value=m[1].trim();
 if((m=txt.match(/(?:الهاتف|Phone)\s*:\s*([+\d][\d\s\-]{6,})/i)))$("cphone").value=m[1].trim();
 if((m=txt.match(/(?:الإيميل|Email)\s*:\s*([^\s\n]+@[^\s\n]+)/i)))$("cmail").value=m[1].trim();
 txt.split(/\n/).forEach(function(line){
  var mm=line.match(/^\s*\d+\)\s*(.+?)\s*(?:×|—|–|-)\s*(\d+)/);
  if(!mm)return;
  var p=findProd(mm[1]);
  if(p){addRow(p.id,parseInt(mm[2],10));found++}else missed.push(mm[1].slice(0,40));
 });
 paint();
 msg.push(found?("تم تحليل "+found+" صنف."):"مفيش أصناف اتقرأت. تأكد إنك لصقت نص الطلب كامل.");
 if(missed.length)msg.push("أصناف مش موجودة في الكتالوج: "+missed.join(" / "));
 $("pmsg").textContent=msg.join(" ");
});
$("demo").addEventListener("click",function(){
 var a=PRODUCTS[0],b=PRODUCTS[3]||PRODUCTS[1];
 $("paste").value="طلب جديد — YQ-261204-7063\n\nالعميل: محل النور للموبايلات\nالهاتف: 01000000000\nالعنوان: شارع الجمهورية، دمنهور، البحيرة\n\nالأصناف:\n1) "+nm(a)+" × 20 "+unitOf(a,20)+"\n2) "+nm(b)+" × 10 "+unitOf(b,10);
 $("pmsg").textContent="";
});
$("add").addEventListener("click",function(){
 var v=$("q").value.trim();if(!v)return;
 var p=findProd(v);
 if(!p){$("pmsg").textContent="مش لاقي المنتج ده في الكتالوج. جرّب جزء من الاسم.";return}
 addRow(p.id,1);$("q").value="";$("pmsg").textContent="";paint();
});
$("allpriced").addEventListener("click",function(){
 var n=0;PRODUCTS.forEach(function(p){if(prices[p.id]!=null){addRow(p.id,1);n++}});
 paint();$("pmsg").textContent=n?("تمت إضافة "+n+" صنف من الأسعار المحفوظة."):"مفيش أسعار محفوظة. اكتب الأسعار الأول واضغط «احفظ الأسعار على الجهاز».";
});
$("savep").addEventListener("click",function(){
 var n=0;rows.forEach(function(r){var p=parseFloat(r.price);if(p>0){prices[r.id]=p;n++}});
 lss(LS_PRICES,prices);paint();
 $("pmsg").textContent="تم حفظ "+n+" سعر على المتصفح ده بس (مش على الموقع).";
});
$("clearp").addEventListener("click",function(){prices={};lss(LS_PRICES,prices);paint();$("pmsg").textContent="تم مسح الأسعار المحفوظة."});
$("clearl").addEventListener("click",function(){rows=[];paint()});
$("copy").addEventListener("click",function(){
 var txt=build(),done=function(){$("copy").textContent="تم النسخ";setTimeout(function(){$("copy").textContent="نسخ النص"},1800)};
 if(navigator.clipboard&&navigator.clipboard.writeText){navigator.clipboard.writeText(txt).then(done).catch(done)}
 else{var a=document.createElement("textarea");a.value=txt;document.body.appendChild(a);a.select();try{document.execCommand("copy")}catch(e){}document.body.removeChild(a);done()}
});
$("print").addEventListener("click",function(){window.print()});

/* ===== his own price sheet: paste it once, keep it portable ===== */
function sheetParse(txt){
 var out={},miss=[],n=0;
 String(txt||"").split(/\r?\n/).forEach(function(line){
  var s=line.trim();
  if(!s||s.charAt(0)==="#"||s.charAt(0)==="//")return;
  var m=s.match(/^(.*?)\s*[=,\t]\s*([0-9]+(?:\.[0-9]+)?)\s*(?:ج\.?م|جنيه|egp)?\s*$/i);
  if(!m)return;
  var key=m[1].replace(/["']/g,"").trim(),price=parseFloat(m[2]);
  if(!(price>0))return;
  var p=/^[0-9]+$/.test(key)?prod(parseInt(key,10)):findProd(key);
  n++;
  if(p)out[p.id]=price;else miss.push(key);
 });
 return {prices:out,miss:miss,lines:n};
}
$("pimp").addEventListener("click",function(){
 var r=sheetParse($("psheet").value),k=0;
 for(var id in r.prices){prices[id]=r.prices[id];k++}
 lss(LS_PRICES,prices);
 rows.forEach(function(row){if(!(parseFloat(row.price)>0)&&prices[row.id]!=null)row.price=prices[row.id]});
 paint();
 var msg=k?("تم تحميل "+k+" سعر وحفظهم على الجهاز."):"مفيش سطور مقروءة. الشكل: اسم الصنف = السعر.";
 if(r.miss.length)msg+=" مش لاقي: "+r.miss.slice(0,4).join("، ")+(r.miss.length>4?" وغيرهم":"");
 $("pmsg2").textContent=msg;
});
$("pexp").addEventListener("click",function(){
 var lines=[];
 for(var id in prices){var p=prod(id);if(p&&parseFloat(prices[id])>0)lines.push(nm(p)+" = "+prices[id])}
 var txt=lines.join("\n");
 $("psheet").value=txt;
 var done=function(){$("pmsg2").textContent=lines.length?("صدّرت "+lines.length+" سعر. انسخهم واحفظهم برة المتصفح."):"لسه مفيش أسعار محفوظة."};
 if(txt&&navigator.clipboard&&navigator.clipboard.writeText){navigator.clipboard.writeText(txt).then(done).catch(done)}
 else done();
});

(function init(){
 var dl=$("plist"),h="";
 PRODUCTS.forEach(function(p){h+="<option value='"+esc(nm(p))+"'>"});
 dl.innerHTML=h;
 paint();
})();
})();
