/* Yaqeen language toggle for the storefront (uses the existing T/X translations). */
(function(){
  var KEY='yq_lang';
  function paint(){
    var b=document.getElementById('lng');
    if(!b)return;
    var en=(window.lang==='en');
    b.textContent=en?'ع':'EN';
    b.setAttribute('aria-label',en?'التبديل إلى العربية':'Switch to English');
    b.setAttribute('lang',en?'ar':'en');
  }
  function apply(l){
    window.lang=l;
    try{localStorage.setItem(KEY,l)}catch(e){}
    try{if(typeof render==='function')render()}catch(e){}
    paint();
  }
  var stored=null;
  try{stored=localStorage.getItem(KEY)}catch(e){}
  if(stored==='en'){apply('en')}else{paint()}
  function hh(){
    var h=document.querySelector('header');
    if(h)document.documentElement.style.setProperty('--hh',Math.round(h.getBoundingClientRect().height)+'px');
  }
  hh();
  window.addEventListener('load',hh);
  window.addEventListener('resize',hh);
  window.addEventListener('orientationchange',hh);
  var btn=document.getElementById('lng');
  if(btn)btn.addEventListener('click',function(e){
    e.preventDefault();
    apply(window.lang==='en'?'ar':'en');
  });
})();
