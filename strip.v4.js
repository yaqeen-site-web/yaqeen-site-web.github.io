/* Yaqeen product ticker: reuses the product photos already on the site. */
(function(){
  var IDS=[1,2,3,4,5,6,7,8,9,10,11,12,13,14];
  var wrap=document.getElementById('ptrack');
  if(!wrap||typeof PRODUCTS==='undefined')return;
  var html='';
  IDS.forEach(function(id){
    var p=null,i;
    for(i=0;i<PRODUCTS.length;i++){if(String(PRODUCTS[i].id)===String(id)){p=PRODUCTS[i];break}}
    if(!p||!p.img)return;
    var u=(p.img&&p.img.indexOf("cdn.shopify.com")>-1)?p.img+(p.img.indexOf("?")>-1?"&":"?")+"width=300":p.img;
    var full=(p.ar||p.en||'').replace(/[<>&"']/g,'');
    var nm=full;
    if(nm.length>18)nm=nm.slice(0,17)+'\u2026';
    html+='<span class="pi" role="button" tabindex="0" data-pid="'+id+'" data-nm="'+full+'"><img src="'+u+'" alt="" decoding="async" fetchpriority="low"><b>'+nm+'</b></span>';
  });
  if(!html)return;
  wrap.innerHTML=html+html;

  /* a tap on a card opens that product: filters the grid to it and scrolls there */
  function openCard(el){
    var nm=el.getAttribute('data-nm')||'';
    var sq=document.getElementById('sq');
    if(!nm||!sq)return;
    sq.value=nm;
    try{sq.dispatchEvent(new Event('input',{bubbles:true}))}catch(e){}
    var pr=document.getElementById('products');
    if(pr)pr.scrollIntoView({behavior:'smooth',block:'start'});
  }
  wrap.addEventListener('click',function(e){
    var el=e.target;
    while(el&&el!==wrap&&!(el.getAttribute&&el.getAttribute('data-pid')))el=el.parentNode;
    if(el&&el!==wrap&&el.getAttribute)openCard(el);
  });
  wrap.addEventListener('keydown',function(e){
    if(e.key!=='Enter'&&e.key!==' ')return;
    var el=e.target;
    if(el&&el.getAttribute&&el.getAttribute('data-pid')){e.preventDefault();openCard(el)}
  });
})();
