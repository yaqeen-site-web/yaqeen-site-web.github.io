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
    html+='<span class="pi"><img src="'+p.img+'" alt="" decoding="async"></span>';
  });
  if(!html)return;
  wrap.innerHTML=html+html;
})();
