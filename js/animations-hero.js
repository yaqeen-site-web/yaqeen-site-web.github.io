(function(){
var rm=window.matchMedia('(prefers-reduced-motion: reduce)').matches;if(rm)return;
var hero=document.querySelector('.hero');
var cv=document.createElement('canvas');hero.appendChild(cv);var cx=cv.getContext('2d'),P=[],W,H,mx=-999,my=-999;
function rs(){W=cv.width=hero.clientWidth;H=cv.height=hero.clientHeight}rs();window.addEventListener('resize',rs);
for(var i=0;i<70;i++)P.push({x:Math.random(),y:Math.random(),r:Math.random()*1.8+.4,s:Math.random()*.0004+.00008,a:Math.random()*.6+.2,p:Math.random()*6});
hero.addEventListener('pointermove',function(e){var r=hero.getBoundingClientRect();mx=e.clientX-r.left;my=e.clientY-r.top});
function dr(t){cx.clearRect(0,0,W,H);P.forEach(function(p){p.y-=p.s*16;if(p.y<0){p.y=1;p.x=Math.random()}var x=p.x*W+Math.sin(t/2000+p.p)*14,y=p.y*H,dx=x-mx,dy=y-my,d=Math.sqrt(dx*dx+dy*dy);if(d<140){x+=dx/d*(140-d)*.3;y+=dy/d*(140-d)*.3}cx.globalAlpha=p.a*(.6+.4*Math.sin(t/700+p.p));cx.fillStyle='#d9b45f';cx.beginPath();cx.arc(x,y,p.r,0,6.283);cx.fill()});requestAnimationFrame(dr)}
requestAnimationFrame(dr);
var pb=document.createElement('div');pb.className='progress';document.body.appendChild(pb);
var h1=document.querySelector('.hero h1'),hin=document.querySelector('.hin');
function sc(){var y=window.scrollY,m=document.documentElement.scrollHeight-innerHeight;pb.style.transform='scaleX('+(m>0?y/m:0)+')';if(y<innerHeight*1.2){hin.style.transform='translateY('+(y*.22)+'px)';hin.style.opacity=Math.max(0,1-y/(innerHeight*.9))}}
window.addEventListener('scroll',sc,{passive:true});
var cur=document.createElement('div');cur.className='cur';document.body.appendChild(cur);var tx=0,ty=0,cxp=0,cyp=0;
window.addEventListener('pointermove',function(e){tx=e.clientX;ty=e.clientY;cur.classList.add('on')});
(function lp(){cxp+=(tx-cxp)*.18;cyp+=(ty-cyp)*.18;cur.style.transform='translate('+cxp+'px,'+cyp+'px)';requestAnimationFrame(lp)})();
document.addEventListener('pointerover',function(e){cur.classList.toggle('big',!!e.target.closest('a,button,.p,input,textarea'))});
document.querySelectorAll('.btn,.wafloat').forEach(function(b){b.addEventListener('pointermove',function(e){var r=b.getBoundingClientRect();b.style.transform='translate('+((e.clientX-r.left-r.width/2)*.25)+'px,'+((e.clientY-r.top-r.height/2)*.35)+'px)'});b.addEventListener('pointerleave',function(){b.style.transform=''})});
})();
