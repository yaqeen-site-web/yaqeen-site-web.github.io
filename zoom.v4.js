/* Yaqeen product image zoom: tap/click a product image to enlarge it. */
(function(){
  var ov=null,img=null,cap=null,btn=null,lastFocus=null;
  function build(){
    ov=document.createElement('div');
    ov.className='zl';
    ov.setAttribute('role','dialog');
    ov.setAttribute('aria-modal','true');
    ov.setAttribute('aria-label','صورة المنتج');
    ov.innerHTML='<button type="button" class="zlx" aria-label="إغلاق">&times;</button><figure><img alt=""><figcaption></figcaption></figure>';
    img=ov.querySelector('img');
    cap=ov.querySelector('figcaption');
    btn=ov.querySelector('.zlx');
    ov.addEventListener('click',function(e){if(e.target===ov||e.target===btn){e.preventDefault();close()}});
  }
  function open(src,alt){
    if(!ov)build();
    lastFocus=document.activeElement;
    img.src=src;
    img.alt=alt||'';
    cap.textContent=alt||'';
    document.body.appendChild(ov);
    document.body.classList.add('zlock');
    requestAnimationFrame(function(){ov.classList.add('on')});
    try{btn.focus({preventScroll:true})}catch(e){}
  }
  function close(){
    if(!ov||!ov.parentNode)return;
    ov.classList.remove('on');
    document.body.classList.remove('zlock');
    setTimeout(function(){if(ov&&ov.parentNode)ov.parentNode.removeChild(ov)},180);
    try{if(lastFocus&&lastFocus.focus)lastFocus.focus({preventScroll:true})}catch(e){}
  }
  document.addEventListener('keydown',function(e){if(e.key==='Escape')close()});
  document.addEventListener('click',function(e){
    if(!e.target||!e.target.closest)return;
    var im=e.target.closest('#grid .p .img img');
    if(!im)return;
    if(e.target.closest('button,a'))return;
    e.preventDefault();
    var card=im.closest('.p');
    var nm=card?card.querySelector('.b b'):null;
    open(im.currentSrc||im.src, nm?nm.textContent:im.alt);
  },true);
})();
