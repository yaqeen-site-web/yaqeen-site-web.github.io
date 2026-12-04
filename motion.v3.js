/* product image motion v2: rAF-throttled pointer tilt (mouse) or one centered card swaying (touch).
   Transform/opacity only, no libraries, no per-frame layout work beyond one rect read. */
(function(){
var rm=window.matchMedia('(prefers-reduced-motion: reduce)').matches;
var grid=document.getElementById('grid');if(!grid||rm)return;
var coarse=window.matchMedia('(pointer:coarse)').matches;
if(!coarse){
  var raf=0,px=0,py=0,cur=null,last=null;
  function apply(){
    raf=0;if(!cur)return;
    var img=cur.querySelector('.img img');if(!img)return;
    var r=cur.getBoundingClientRect(),x=(px-r.left)/r.width-.5,y=(py-r.top)/r.height-.5;
    img.style.setProperty('--ix',(x*15).toFixed(2)+'deg');
    img.style.setProperty('--iy',(y*10).toFixed(2)+'deg');
    cur.style.setProperty('--gx',((x+.5)*100).toFixed(0)+'%');
    cur.style.setProperty('--gy',((y+.5)*100).toFixed(0)+'%');
  }
  function setAct(el){if(last&&last!==el)last.classList.remove('act');if(el)el.classList.add('act');last=el;cur=el}
  grid.addEventListener('pointermove',function(e){
    px=e.clientX;py=e.clientY;
    var p=e.target.closest?e.target.closest('.p.mv'):null;
    if(p!==cur)setAct(p);
    if(p&&!raf)raf=requestAnimationFrame(apply);
  },{passive:true});
  grid.addEventListener('pointerleave',function(){setAct(null)},{passive:true});
}else{
  var vis=[],curC=null,tick=0;
  function pick(){
    if(tick)return;
    tick=requestAnimationFrame(function(){
      tick=0;
      var mid=window.innerHeight/2,best=null,bd=1e9;
      for(var i=0;i<vis.length;i++){
        var r=vis[i].getBoundingClientRect();
        if(r.bottom<0||r.top>window.innerHeight)continue;
        var d=Math.abs(r.top+r.height/2-mid);
        if(d<bd){bd=d;best=vis[i]}
      }
      if(best!==curC){if(curC)curC.classList.remove('center');if(best)best.classList.add('center');curC=best}
    });
  }
  var io=new IntersectionObserver(function(es){
    es.forEach(function(e){
      var i=vis.indexOf(e.target);
      if(e.isIntersecting){if(i<0)vis.push(e.target)}
      else if(i>-1){vis.splice(i,1);if(e.target===curC){e.target.classList.remove('center');curC=null}}
    });
    pick();
  },{rootMargin:'120px 0px 120px 0px'});
  var watch=function(){document.querySelectorAll('.p.mv:not(.mw)').forEach(function(p){p.classList.add('mw');io.observe(p)})};
  watch();new MutationObserver(watch).observe(grid,{childList:true});
  window.addEventListener('scroll',pick,{passive:true});
  window.addEventListener('resize',pick,{passive:true});
  pick();
}
})();
